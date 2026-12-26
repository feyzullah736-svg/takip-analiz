package com.takipanaliz.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.Locale
import java.util.zip.ZipInputStream

data class ImportResult(
    val followers: List<AccountEntry>,
    val following: List<AccountEntry>,
    val pendingRequests: List<AccountEntry>,
    val matchedFiles: List<String>
)

class ImportException(message: String) : Exception(message)

object InstagramParser {

    /**
     * Parses an official Instagram Data Export ZIP stream.
     * Scans all `.json` entries, matching `followers_*.json`, `following.json`,
     * and optionally `pending_follow_requests.json`.
     */
    fun parseZipStream(inputStream: InputStream): ImportResult {
        val followersMap = linkedMapOf<String, AccountEntry>()
        val followingMap = linkedMapOf<String, AccountEntry>()
        val pendingMap = linkedMapOf<String, AccountEntry>()
        val matchedFiles = mutableListOf<String>()
        var foundFollowing = false
        var foundFollowers = false

        ZipInputStream(inputStream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val rawName = entry.name.replace('\\', '/')
                if (!entry.isDirectory && rawName.lowercase(Locale.ROOT).endsWith(".json")) {
                    val fileName = rawName.substringAfterLast('/').lowercase(Locale.ROOT)
                    val pathLower = rawName.lowercase(Locale.ROOT)

                    val isFollowingFile = isFollowingFileName(fileName, pathLower)
                    val isFollowersFile = isFollowersFileName(fileName, pathLower)
                    val isPendingFile = isPendingFileName(fileName)

                    if (isFollowingFile || isFollowersFile || isPendingFile) {
                        val jsonText = readStreamUtf8(zis)
                        val entries = parseEntriesFromJson(jsonText)
                        when {
                            isFollowingFile -> {
                                foundFollowing = true
                                mergeEntries(followingMap, entries)
                                matchedFiles.add(rawName.substringAfterLast('/'))
                            }
                            isFollowersFile -> {
                                foundFollowers = true
                                mergeEntries(followersMap, entries)
                                matchedFiles.add(rawName.substringAfterLast('/'))
                            }
                            isPendingFile -> {
                                mergeEntries(pendingMap, entries)
                                matchedFiles.add(rawName.substringAfterLast('/'))
                            }
                        }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        if (!foundFollowing && !foundFollowers) {
            throw ImportException(
                "ZIP içinde takipçi/takip edilen JSON dosyaları bulunamadı. " +
                    "Meta Hesaplar Merkezi'nden indirirken format olarak 'JSON' seçtiğinizden " +
                    "ve 'Takipçiler ve takip edilenler' bilgisini dahil ettiğinizden emin olun."
            )
        }
        if (!foundFollowing) {
            throw ImportException("ZIP içinde 'following.json' dosyası bulunamadı.")
        }
        if (!foundFollowers) {
            throw ImportException("ZIP içinde 'followers_1.json' (takipçiler) dosyası bulunamadı.")
        }

        return ImportResult(
            followers = followersMap.values.toList(),
            following = followingMap.values.toList(),
            pendingRequests = pendingMap.values.toList(),
            matchedFiles = matchedFiles.distinct()
        )
    }

    /**
     * Parses one or more separately selected `.json` files.
     */
    fun parseJsonFiles(files: List<Pair<String, InputStream>>): ImportResult {
        val followersMap = linkedMapOf<String, AccountEntry>()
        val followingMap = linkedMapOf<String, AccountEntry>()
        val pendingMap = linkedMapOf<String, AccountEntry>()
        val matchedFiles = mutableListOf<String>()
        var foundFollowing = false
        var foundFollowers = false

        for ((displayName, stream) in files) {
            val fileName = displayName.substringAfterLast('/').lowercase(Locale.ROOT)
            val jsonText = stream.use { readStreamUtf8(it) }
            val trimmed = jsonText.trim()
            if (trimmed.isEmpty()) continue

            val classified = classifyJsonFile(fileName, trimmed)
            val entries = parseEntriesFromJson(trimmed)
            when (classified) {
                FileKind.FOLLOWING -> {
                    foundFollowing = true
                    mergeEntries(followingMap, entries)
                    matchedFiles.add(displayName)
                }
                FileKind.FOLLOWERS -> {
                    foundFollowers = true
                    mergeEntries(followersMap, entries)
                    matchedFiles.add(displayName)
                }
                FileKind.PENDING -> {
                    mergeEntries(pendingMap, entries)
                    matchedFiles.add(displayName)
                }
                FileKind.UNKNOWN -> Unit
            }
        }

        if (!foundFollowing || !foundFollowers) {
            val missing = buildList {
                if (!foundFollowers) add("followers_1.json")
                if (!foundFollowing) add("following.json")
            }.joinToString(" ve ")
            throw ImportException("Eksik dosya: $missing bulunamadı. Lütfen hem takipçi hem takip edilen JSON dosyasını birlikte seçin.")
        }

        return ImportResult(
            followers = followersMap.values.toList(),
            following = followingMap.values.toList(),
            pendingRequests = pendingMap.values.toList(),
            matchedFiles = matchedFiles.distinct()
        )
    }

    private enum class FileKind { FOLLOWING, FOLLOWERS, PENDING, UNKNOWN }

    private fun isFollowingFileName(fileName: String, pathLower: String): Boolean {
        if (fileName == "following.json") return true
        if (fileName.startsWith("following_") && fileName.endsWith(".json") &&
            !fileName.contains("hashtag") && !fileName.contains("topic")
        ) {
            // e.g. following_1.json, but ignore following_hashtags.json
            return pathLower.contains("followers_and_following") ||
                Regex("^following_\\d+\\.json$").matches(fileName)
        }
        return false
    }

    private fun isFollowersFileName(fileName: String, pathLower: String): Boolean {
        if (fileName == "followers.json") return true
        if (Regex("^followers_\\d+\\.json$").matches(fileName)) return true
        return fileName.startsWith("followers") && fileName.endsWith(".json") &&
            !fileName.contains("hashtag") && !fileName.contains("pending") &&
            !fileName.contains("removed") && !fileName.contains("blocked") &&
            !fileName.contains("hide") && pathLower.contains("followers_and_following")
    }

    private fun isPendingFileName(fileName: String): Boolean {
        return fileName == "pending_follow_requests.json"
    }

    private fun classifyJsonFile(fileName: String, content: String): FileKind {
        return when {
            isFollowingFileName(fileName, fileName) -> FileKind.FOLLOWING
            isFollowersFileName(fileName, fileName) -> FileKind.FOLLOWERS
            isPendingFileName(fileName) -> FileKind.PENDING
            content.startsWith("{") && content.contains("\"relationships_following\"") -> FileKind.FOLLOWING
            content.startsWith("{") && content.contains("\"relationships_follow_requests_sent\"") -> FileKind.PENDING
            content.startsWith("[") -> FileKind.FOLLOWERS
            else -> FileKind.UNKNOWN
        }
    }

    /**
     * Extracts [AccountEntry] items from all known Instagram export JSON formats:
     * 1. Classic array: `[{"title": "", "string_list_data": [{"href": "...", "value": "user", "timestamp": 123}]}]`
     * 2. Wrapped object: `{"relationships_following": [...]}`
     * 3. Newer 2025/2026 `following.json`: `{"relationships_following": [{"title": "user", "string_list_data": [{"href": "https://www.instagram.com/_u/user", "timestamp": 123}]}]}`
     * 4. Bare array/object entries containing `username` or `value`
     */
    internal fun parseEntriesFromJson(rawJson: String): List<AccountEntry> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return emptyList()

        val result = mutableListOf<AccountEntry>()
        try {
            if (trimmed.startsWith("[")) {
                extractFromArray(JSONArray(trimmed), result)
            } else if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = root.opt(key)
                    if (value is JSONArray) {
                        extractFromArray(value, result)
                    }
                }
            }
        } catch (e: Exception) {
            throw ImportException("JSON dosyası okunamadı: ${e.localizedMessage ?: "Geçersiz format"}")
        }
        return result
    }

    private fun extractFromArray(array: JSONArray, out: MutableList<AccountEntry>) {
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val topTitle = item.optString("title", "").trim()
            val stringList = item.optJSONArray("string_list_data")

            if (stringList != null && stringList.length() > 0) {
                for (j in 0 until stringList.length()) {
                    val data = stringList.optJSONObject(j) ?: continue
                    val value = data.optString("value", "").trim()
                    val href = data.optString("href", "").trim()
                    val timestamp = data.optLong("timestamp", 0L)

                    val rawUsername = when {
                        value.isNotEmpty() -> value
                        topTitle.isNotEmpty() -> topTitle
                        href.isNotEmpty() -> extractUsernameFromHref(href)
                        else -> ""
                    }
                    val username = normalizeUsername(rawUsername)
                    if (username.isNotEmpty()) {
                        out.add(
                            AccountEntry(
                                username = username,
                                href = "https://www.instagram.com/$username/",
                                timestampSeconds = timestamp
                            )
                        )
                    }
                }
            } else if (topTitle.isNotEmpty()) {
                val username = normalizeUsername(topTitle)
                if (username.isNotEmpty()) {
                    out.add(
                        AccountEntry(
                            username = username,
                            href = "https://www.instagram.com/$username/",
                            timestampSeconds = item.optLong("timestamp", 0L)
                        )
                    )
                }
            }
        }
    }

    internal fun extractUsernameFromHref(href: String): String {
        val cleaned = href
            .substringBefore('?')
            .substringBefore('#')
            .trimEnd('/')
        val segment = cleaned.substringAfterLast('/')
        return if (segment.equals("_u", ignoreCase = true)) "" else segment
    }

    internal fun normalizeUsername(raw: String): String {
        return raw.trim()
            .removePrefix("@")
            .trimEnd('/')
            .lowercase(Locale.ROOT)
    }

    private fun mergeEntries(target: MutableMap<String, AccountEntry>, items: List<AccountEntry>) {
        for (item in items) {
            val existing = target[item.username]
            if (existing == null || item.timestampSeconds > existing.timestampSeconds) {
                target[item.username] = item
            }
        }
    }

    private fun readStreamUtf8(stream: InputStream): String {
        val buffer = ByteArray(8192)
        val out = ByteArrayOutputStream()
        while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            out.write(buffer, 0, read)
        }
        return out.toString(Charsets.UTF_8.name())
    }

    /** Sample dataset for immediate preview before downloading the user's real archive. */
    fun createSampleSnapshot(nowMillis: Long = System.currentTimeMillis()): AnalysisSnapshot {
        val nowSec = nowMillis / 1000L
        val day = 86_400L

        val mutualNames = listOf(
            "ahmet.yilmaz", "zeynep_kaya", "mehmet.demir", "elif.ozkan",
            "caner.arslan", "selin.ayd", "burak.celik", "deniz_kurt",
            "emre.sahin", "merve.koc", "tolga.ertas", "ayse.polat"
        )
        val nonFollowerNames = listOf(
            "marka_magaza_tr", "kahve.kulturu", "minimal_dekor", "gezi_gunlukleri",
            "teknoloji_notlari", "fitness_rehber", "sokak_modasi", "foto_atolye",
            "yemek_tariflerim", "kedi_videolari", "tasarim_ilham", "kitap_kulubu_34",
            "araba_tutkusu", "dagcilik_ekibi"
        )
        val fanNames = listOf(
            "eski_komsu", "kampus_arkadas", "grafik_merakli", "muzik_keyfi_06", "istanbul_yagmur"
        )

        val followers = (mutualNames + fanNames).mapIndexed { idx, name ->
            AccountEntry(username = name, timestampSeconds = nowSec - (idx + 3) * day * 4)
        }
        val following = (mutualNames + nonFollowerNames).mapIndexed { idx, name ->
            AccountEntry(username = name, timestampSeconds = nowSec - (idx + 1) * day * 3)
        }

        // Simulate 2 accounts that unfollowed since a previous snapshot
        val previousFollowers = followers.map { it.username }.toSet() + setOf("gezi_gunlukleri", "foto_atolye")

        return AnalysisSnapshot(
            followers = followers,
            following = following,
            pendingRequests = listOf(
                AccountEntry("ozel_hesap_deneme", timestampSeconds = nowSec - 5 * day)
            ),
            importedAtMillis = nowMillis,
            sourceLabel = "Örnek Veri Seti",
            previousFollowerUsernames = previousFollowers,
            isSample = true
        )
    }
}
