package com.takipanaliz.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

/**
 * Atomic, offline-only local persistence stored inside app private files directory.
 */
class LocalStore(context: Context) {
    private val appContext = context.applicationContext
    private val dataFile: File = File(appContext.filesDir, "takip_analiz_state.json")

    fun load(): PersistedData {
        if (!dataFile.exists()) return PersistedData()
        return try {
            val text = dataFile.readText(Charsets.UTF_8)
            val root = JSONObject(text)

            val snapshot = root.optJSONObject("snapshot")?.let { snapJson ->
                AnalysisSnapshot(
                    followers = readEntries(snapJson.optJSONArray("followers")),
                    following = readEntries(snapJson.optJSONArray("following")),
                    pendingRequests = readEntries(snapJson.optJSONArray("pendingRequests")),
                    importedAtMillis = snapJson.optLong("importedAtMillis", 0L),
                    sourceLabel = snapJson.optString("sourceLabel", ""),
                    previousFollowerUsernames = readStringSet(snapJson.optJSONArray("previousFollowerUsernames")),
                    isSample = snapJson.optBoolean("isSample", false)
                )
            }

            val settingsJson = root.optJSONObject("settings")
            val themeName = settingsJson?.optString("themeMode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
            val openModeName = settingsJson?.optString("openProfileMode", OpenProfileMode.INSTAGRAM_APP.name)
                ?: OpenProfileMode.INSTAGRAM_APP.name
            val settings = AppSettings(
                dailyLimit = settingsJson?.optInt("dailyLimit", 25)?.coerceIn(1, 5000) ?: 25,
                dailyReminderEnabled = settingsJson?.optBoolean("dailyReminderEnabled", false) ?: false,
                refreshReminderDays = settingsJson?.optInt("refreshReminderDays", 0) ?: 0,
                themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM),
                openProfileMode = runCatching { OpenProfileMode.valueOf(openModeName) }
                    .getOrDefault(OpenProfileMode.INSTAGRAM_APP)
            )

            val todayIso = LocalDate.now().toString()
            val storedDate = root.optString("dailyDateIso", "")
            val dailyCount = if (storedDate == todayIso) root.optInt("dailyCount", 0) else 0

            PersistedData(
                snapshot = snapshot,
                whitelist = readStringSet(root.optJSONArray("whitelist")),
                markedUnfollowed = readStringSet(root.optJSONArray("markedUnfollowed")),
                dailyDateIso = todayIso,
                dailyCount = dailyCount,
                settings = settings
            )
        } catch (_: Exception) {
            PersistedData()
        }
    }

    fun save(data: PersistedData) {
        val root = JSONObject()

        data.snapshot?.let { snap ->
            val snapJson = JSONObject()
            snapJson.put("followers", writeEntries(snap.followers))
            snapJson.put("following", writeEntries(snap.following))
            snapJson.put("pendingRequests", writeEntries(snap.pendingRequests))
            snapJson.put("importedAtMillis", snap.importedAtMillis)
            snapJson.put("sourceLabel", snap.sourceLabel)
            snapJson.put("previousFollowerUsernames", writeStringSet(snap.previousFollowerUsernames))
            snapJson.put("isSample", snap.isSample)
            root.put("snapshot", snapJson)
        }

        root.put("whitelist", writeStringSet(data.whitelist))
        root.put("markedUnfollowed", writeStringSet(data.markedUnfollowed))
        root.put("dailyDateIso", data.dailyDateIso.ifEmpty { LocalDate.now().toString() })
        root.put("dailyCount", data.dailyCount)

        val settingsJson = JSONObject()
        settingsJson.put("dailyLimit", data.settings.dailyLimit)
        settingsJson.put("dailyReminderEnabled", data.settings.dailyReminderEnabled)
        settingsJson.put("refreshReminderDays", data.settings.refreshReminderDays)
        settingsJson.put("themeMode", data.settings.themeMode.name)
        settingsJson.put("openProfileMode", data.settings.openProfileMode.name)
        root.put("settings", settingsJson)

        val tmpFile = File(appContext.filesDir, "takip_analiz_state.json.tmp")
        tmpFile.writeText(root.toString(), Charsets.UTF_8)
        if (!tmpFile.renameTo(dataFile)) {
            dataFile.writeText(root.toString(), Charsets.UTF_8)
            tmpFile.delete()
        }
    }

    fun clearAll() {
        if (dataFile.exists()) dataFile.delete()
    }

    private fun readEntries(array: JSONArray?): List<AccountEntry> {
        if (array == null) return emptyList()
        val list = ArrayList<AccountEntry>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val username = obj.optString("u", "")
            if (username.isNotEmpty()) {
                list.add(
                    AccountEntry(
                        username = username,
                        href = "https://www.instagram.com/$username/",
                        timestampSeconds = obj.optLong("t", 0L)
                    )
                )
            }
        }
        return list
    }

    private fun writeEntries(entries: List<AccountEntry>): JSONArray {
        val array = JSONArray()
        for (entry in entries) {
            val obj = JSONObject()
            obj.put("u", entry.username)
            obj.put("t", entry.timestampSeconds)
            array.put(obj)
        }
        return array
    }

    private fun readStringSet(array: JSONArray?): Set<String> {
        if (array == null) return emptySet()
        val set = LinkedHashSet<String>(array.length())
        for (i in 0 until array.length()) {
            val value = array.optString(i, "")
            if (value.isNotEmpty()) set.add(value)
        }
        return set
    }

    private fun writeStringSet(set: Set<String>): JSONArray {
        val array = JSONArray()
        for (value in set) {
            array.put(value)
        }
        return array
    }
}
