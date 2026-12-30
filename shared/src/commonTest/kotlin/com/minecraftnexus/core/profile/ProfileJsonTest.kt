package com.minecraftnexus.core.profile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ProfileJsonTest {

    @Test
    fun roundTripPreservesSelection() {
        val encoded = ProfileJson.encode(Profile(Profile.CURRENT_SCHEMA_VERSION, "nexus-1.21"))
        val decoded = assertIs<ProfileLoadResult.Loaded>(ProfileJson.decode(encoded))
        assertEquals("nexus-1.21", decoded.profile.selectedVersionId)
        assertEquals(Profile.CURRENT_SCHEMA_VERSION, decoded.profile.schemaVersion)
    }

    @Test
    fun encodeAlwaysWritesCurrentSchemaVersion() {
        // A stale in-memory object must not be able to downgrade the on-disk schema.
        val encoded = ProfileJson.encode(Profile(0, "a"))
        assertEquals(Profile.CURRENT_SCHEMA_VERSION, ProfileJson.decode(encoded).loadedVersion())
    }

    @Test
    fun invalidJsonIsCorrupt() {
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode("{not json"))
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode(""))
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode("[]"))
    }

    @Test
    fun missingOrInvalidSchemaVersionIsCorrupt() {
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode("""{"selectedVersionId":"a"}"""))
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode("""{"schemaVersion":0}"""))
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode("""{"schemaVersion":"one"}"""))
        // Non-primitive schemaVersion elements must not throw.
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode("""{"schemaVersion":{"v":1}}"""))
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode("""{"schemaVersion":[1]}"""))
        assertIs<ProfileLoadResult.Corrupt>(ProfileJson.decode("""{"schemaVersion":null}"""))
    }

    @Test
    fun newerSchemaIsReportedBeforeDecoding() {
        val result = ProfileJson.decode("""{"schemaVersion":99,"unknownField":true}""")
        assertEquals(99, assertIs<ProfileLoadResult.NewerSchema>(result).foundVersion)
    }

    @Test
    fun unknownFieldsInCurrentSchemaAreIgnored() {
        val result = ProfileJson.decode("""{"schemaVersion":1,"selectedVersionId":"a","extra":"x"}""")
        assertEquals("a", assertIs<ProfileLoadResult.Loaded>(result).profile.selectedVersionId)
    }

    @Test
    fun nullSelectionIsRepresentable() {
        val decoded = assertIs<ProfileLoadResult.Loaded>(
            ProfileJson.decode(ProfileJson.encode(Profile(Profile.CURRENT_SCHEMA_VERSION, null))),
        )
        assertNull(decoded.profile.selectedVersionId)
    }

    private fun ProfileLoadResult.loadedVersion(): Int = (this as ProfileLoadResult.Loaded).profile.schemaVersion
}
