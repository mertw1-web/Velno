package com.minecraftnexus.core.catalog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VersionCatalogTest {

    private fun summary(id: String) = VersionSummary(id, "Version $id", ReleaseChannel.RELEASE)

    @Test
    fun rejectsEmptyCatalog() {
        assertFailsWith<IllegalArgumentException> { VersionCatalog(emptyList()) }
    }

    @Test
    fun rejectsBlankIds() {
        assertFailsWith<IllegalArgumentException> { VersionCatalog(listOf(summary(" "))) }
    }

    @Test
    fun rejectsDuplicateIds() {
        assertFailsWith<IllegalArgumentException> {
            VersionCatalog(listOf(summary("a"), summary("a")))
        }
    }

    @Test
    fun findsKnownAndRejectsUnknown() {
        val catalog = VersionCatalog(listOf(summary("a"), summary("b")))
        assertEquals("Version b", catalog.find("b")?.name)
        assertNull(catalog.find("missing"))
        assertTrue(catalog.contains("a"))
        assertFalse(catalog.contains("missing"))
    }
}
