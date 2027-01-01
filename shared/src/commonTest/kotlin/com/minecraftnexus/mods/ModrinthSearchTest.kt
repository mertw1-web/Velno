package com.minecraftnexus.mods

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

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

    @Test
    fun hitTagsPreferDisplayCategories() {
        val withDisplay = json.decodeFromString<ModrinthHit>(
            """{"project_id":"p","categories":["fabric"],"display_categories":["optimization","adventure"]}""",
        )
        assertEquals(listOf("optimization", "adventure"), withDisplay.tags)

        val withoutDisplay = json.decodeFromString<ModrinthHit>(
            """{"project_id":"p","categories":["fabric","forge"]}""",
        )
        assertEquals(listOf("fabric", "forge"), withoutDisplay.tags)
    }

    @Test
    fun hitWithoutIconOrAuthorParsesToNullsAndBlanks() {
        val hit = json.decodeFromString<ModrinthHit>("""{"project_id":"p"}""")
        assertNull(hit.iconLink)
        assertNull(hit.iconUrl)
        assertEquals("", hit.author)
        assertTrue(hit.versions.isEmpty())
        assertTrue(hit.tags.isEmpty())
        assertEquals(0, hit.downloads)
    }

    @Test
    fun projectParsesFullPayloadIncludingGalleryAndLinks() {
        val project = json.decodeFromString<ModrinthProject>(
            """
            {
              "id": "AANobbMI",
              "slug": "sodium",
              "title": "Sodium",
              "description": "Fast renderer",
              "body": "## Sodium\nPerformance.",
              "icon_url": "https://cdn.modrinth.com/sodium.png",
              "downloads": 42000000,
              "version_ids": ["v1", "v2"],
              "categories": ["optimization"],
              "loaders": ["fabric", "neoforge"],
              "game_versions": ["1.21.4", "1.21.3"],
              "source_url": "https://github.com/example",
              "issues_url": "https://github.com/example/issues",
              "gallery": [
                {"url": "https://cdn.modrinth.com/g1.png", "featured": true, "title": "In game"},
                {"url": "https://cdn.modrinth.com/g2.png"}
              ]
            }
            """.trimIndent(),
        )
        assertEquals("AANobbMI", project.id)
        assertEquals("sodium", project.slug)
        assertEquals("Sodium", project.title)
        assertEquals(42000000, project.downloads)
        assertEquals(listOf("v1", "v2"), project.versionIds)
        assertEquals(listOf("fabric", "neoforge"), project.loaders)
        assertEquals(listOf("1.21.4", "1.21.3"), project.gameVersions)
        assertEquals("https://github.com/example", project.sourceUrl)
        assertNull(project.wikiUrl)
        assertEquals(2, project.gallery.size)
        assertTrue(project.gallery[0].featured)
        assertEquals("In game", project.gallery[0].title)
        assertNull(project.gallery[1].title)
    }

    @Test
    fun projectWithOnlyIdUsesDefaults() {
        val project = json.decodeFromString<ModrinthProject>("""{"id":"x"}""")
        assertEquals("x", project.id)
        assertEquals("", project.title)
        assertNull(project.iconUrl)
        assertTrue(project.gallery.isEmpty())
        assertTrue(project.loaders.isEmpty())
        assertTrue(project.gameVersions.isEmpty())
    }

    @Test
    fun projectIgnoreUnknownFields() {
        val project = json.decodeFromString<ModrinthProject>(
            """{"id":"x","title":"Y","status":"approved","followers":99,"licensed":{}}""",
        )
        assertEquals("Y", project.title)
    }

    @Test
    fun versionParsesFilesAndLoaders() {
        val versions = json.decodeFromString<List<ModrinthVersion>>(
            """
            [
              {
                "id": "v1",
                "name": "Sodium 0.6.0",
                "version_number": "0.6.0",
                "game_versions": ["1.21.4"],
                "loaders": ["fabric"],
                "date_published": "2025-03-01T10:00:00Z",
                "downloads": 1200,
                "files": [
                  {"filename": "sodium.jar", "url": "https://cdn/sodium.jar", "primary": true, "size": 123456},
                  {"filename": "sodium-sources.jar", "url": "https://cdn/sources.jar", "primary": false, "size": 98765}
                ]
              }
            ]
            """.trimIndent(),
        )
        assertEquals(1, versions.size)
        val v = versions[0]
        assertEquals("Sodium 0.6.0", v.name)
        assertEquals("0.6.0", v.versionNumber)
        assertEquals(listOf("fabric"), v.loaders)
        assertEquals("2025-03-01T10:00:00Z", v.datePublished)
        assertEquals(2, v.files.size)
        val primary = v.files.first { it.primary }
        assertEquals("sodium.jar", primary.filename)
        assertEquals("https://cdn/sodium.jar", primary.url)
        assertEquals(123456, primary.size)
        assertEquals(98765, v.files.last().size)
    }

    @Test
    fun versionWithMissingFilesIsEmpty() {
        val v = json.decodeFromString<ModrinthVersion>("""{"id":"v2"}""")
        assertTrue(v.files.isEmpty())
        assertEquals("", v.name)
        assertEquals(0, v.downloads)
    }

    @Test
    fun sortMapsToModrinthApiValues() {
        assertEquals("relevance", ModSort.RELEVANCE.apiValue)
        assertEquals("downloads", ModSort.DOWNLOADS.apiValue)
        assertEquals("updated", ModSort.UPDATED.apiValue)
        assertEquals("newest", ModSort.NEWEST.apiValue)
        assertEquals(4, ModSort.entries.size)
    }

    @Test
    fun loaderMapsToModrinthCategoryValues() {
        assertEquals("neoforge", ModLoader.NEOFORGE.apiValue)
        assertEquals(setOf("fabric", "forge", "neoforge", "quilt"), ModLoader.entries.map { it.apiValue }.toSet())
    }

    @Test
    fun malformedSearchResponseThrowsInsteadOfSilentlyEmpty() {
        assertFailsWith<SerializationException> {
            json.decodeFromString<ModrinthSearchResponse>("""{"hits":"not-a-list"}""")
        }
    }

    @Test
    fun malformedProjectTypeThrows() {
        assertFailsWith<SerializationException> {
            json.decodeFromString<ModrinthProject>("""{"id":"x","gallery":"nope"}""")
        }
    }
}