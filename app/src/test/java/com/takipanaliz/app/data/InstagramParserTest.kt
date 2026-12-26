package com.takipanaliz.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class InstagramParserTest {

    @Test
    fun parsesClassicAndNewFollowingZipFormats() {
        val followersJson = """
            [
              {
                "title": "",
                "string_list_data": [
                  { "href": "https://www.instagram.com/alice", "value": "Alice", "timestamp": 1700000100 }
                ]
              },
              {
                "title": "",
                "string_list_data": [
                  { "href": "https://www.instagram.com/bob", "value": "bob", "timestamp": 1700000200 }
                ]
              }
            ]
        """.trimIndent()

        // Newer Instagram export stores username in `title` and `_u/` in href without `value`
        val followingJson = """
            {
              "relationships_following": [
                {
                  "title": "alice",
                  "string_list_data": [
                    { "href": "https://www.instagram.com/_u/alice", "timestamp": 1700000300 }
                  ]
                },
                {
                  "title": "charlie_dev",
                  "string_list_data": [
                    { "href": "https://www.instagram.com/_u/charlie_dev", "timestamp": 1700000400 }
                  ]
                },
                {
                  "title": "",
                  "string_list_data": [
                    { "href": "https://www.instagram.com/dana.art/", "timestamp": 1700000500 }
                  ]
                }
              ]
            }
        """.trimIndent()

        val zipBytes = createZip(
            mapOf(
                "connections/followers_and_following/followers_1.json" to followersJson,
                "connections/followers_and_following/following.json" to followingJson,
                "connections/followers_and_following/following_hashtags.json" to "[]"
            )
        )

        val result = InstagramParser.parseZipStream(ByteArrayInputStream(zipBytes))
        assertEquals(2, result.followers.size)
        assertEquals(3, result.following.size)

        val snapshot = AnalysisSnapshot(
            followers = result.followers,
            following = result.following,
            previousFollowerUsernames = setOf("alice", "bob", "charlie_dev")
        )

        assertEquals(listOf("charlie_dev", "dana.art"), snapshot.nonFollowers.map { it.username })
        assertEquals(listOf("bob"), snapshot.fans.map { it.username })
        assertEquals(listOf("alice"), snapshot.mutuals.map { it.username })
        assertEquals(setOf("charlie_dev"), snapshot.lostFollowers)
    }

    @Test
    fun mergesMultipleFollowerFiles() {
        val f1 = """[{"string_list_data":[{"value":"user1","timestamp":10}]}]"""
        val f2 = """[{"string_list_data":[{"value":"user2","timestamp":20}]}]"""
        val following = """{"relationships_following":[{"title":"user1","string_list_data":[{"href":"https://www.instagram.com/_u/user1","timestamp":30}]},{"title":"user3","string_list_data":[{"href":"https://www.instagram.com/_u/user3","timestamp":40}]}]}"""

        val zipBytes = createZip(
            mapOf(
                "connections/followers_and_following/followers_1.json" to f1,
                "connections/followers_and_following/followers_2.json" to f2,
                "connections/followers_and_following/following.json" to following
            )
        )

        val result = InstagramParser.parseZipStream(ByteArrayInputStream(zipBytes))
        assertEquals(setOf("user1", "user2"), result.followers.map { it.username }.toSet())
        val snap = AnalysisSnapshot(followers = result.followers, following = result.following)
        assertEquals(listOf("user3"), snap.nonFollowers.map { it.username })
    }

    @Test
    fun sampleSnapshotHasMeaningfulData() {
        val sample = InstagramParser.createSampleSnapshot()
        assertTrue(sample.nonFollowers.isNotEmpty())
        assertTrue(sample.fans.isNotEmpty())
        assertTrue(sample.mutuals.isNotEmpty())
        assertTrue(sample.lostFollowers.isNotEmpty())
    }

    private fun createZip(entries: Map<String, String>): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { zos ->
            for ((name, content) in entries) {
                zos.putNextEntry(ZipEntry(name))
                zos.write(content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
        return bos.toByteArray()
    }
}
