package com.minecraftnexus.mods

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ModrinthSearchTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun searchResponseParsesHits() {
        val response = json.decodeFromString<ModrinthSearchResponse>(
            """
            {
              "hits": [
                {
                  "project_id": "project-1",
                  "slug": "example-mod",
                  "title": "Example Mod",
                  "description": "An example mod.",
                  "author": "ExampleAuthor",
                  "icon_url": "https://cdn.modrinth.com/data/icon.png",
                  "downloads": 12345,
                  "versions": ["1.21.4"],
                  "categories": ["fabric"]
                }
              ],
              "offset": 0,
              "limit": 10,
              "total_hits": 1
            }
        """.trimIndent(),
        )

        assertEquals(1, response.hits.size)
        val hit = response.hits[0]
        assertEquals("project-1", hit.projectId)
        assertEquals("Example Mod", hit.title)
        assertEquals("https://cdn.modrinth.com/data/icon.png", hit.iconLink)
        assertEquals(12345, hit.downloads)
        assertEquals(listOf("1.21.4"), hit.versions)
        assertEquals(1, response.totalHits)
        assertEquals(10, response.limit)
    }
}