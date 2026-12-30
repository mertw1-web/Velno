package com.minecraftnexus.testing

import com.minecraftnexus.core.profile.Profile
import com.minecraftnexus.core.profile.ProfileLoadResult
import com.minecraftnexus.core.profile.ProfileStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/**
 * Shared behavioural contract for every real [ProfileStore] implementation.
 *
 * Host test classes extend this and supply a store backed by their real filesystem
 * root, then clean up afterwards. Keeping the cases here prevents Android and
 * Windows from drifting apart.
 *
 * Lives in a normal module (not a test source set) so both hosts can consume it.
 */
abstract class ProfileStoreContract {

    /** Creates a store with no pre-existing file in a fresh temporary directory. */
    protected abstract suspend fun freshStore(): ProfileStore

    /** Writes raw text at the profile path, bypassing the store, to simulate damage. */
    protected abstract suspend fun writeRawProfile(content: String)

    /** Removes any leftover files. */
    protected abstract suspend fun cleanup()

    @Test
    fun missingFileMeansFirstUse() = runTest {
        val store = freshStore()
        try {
            assertIs<ProfileLoadResult.Missing>(store.load())
        } finally {
            cleanup()
        }
    }

    @Test
    fun saveThenLoadRoundTrips() = runTest {
        val store = freshStore()
        try {
            store.save(Profile(Profile.CURRENT_SCHEMA_VERSION, "b"))
            val loaded = assertIs<ProfileLoadResult.Loaded>(store.load())
            assertEquals("b", loaded.profile.selectedVersionId)
        } finally {
            cleanup()
        }
    }

    @Test
    fun saveReplacesPreviousValue() = runTest {
        val store = freshStore()
        try {
            store.save(Profile(Profile.CURRENT_SCHEMA_VERSION, "a"))
            store.save(Profile(Profile.CURRENT_SCHEMA_VERSION, "b"))
            val loaded = assertIs<ProfileLoadResult.Loaded>(store.load())
            assertEquals("b", loaded.profile.selectedVersionId)
        } finally {
            cleanup()
        }
    }

    @Test
    fun corruptFileIsReportedNotOverwritten() = runTest {
        val store = freshStore()
        try {
            writeRawProfile("{not valid json")
            assertIs<ProfileLoadResult.Corrupt>(store.load())
        } finally {
            cleanup()
        }
    }

    @Test
    fun newerSchemaIsReported() = runTest {
        val store = freshStore()
        try {
            writeRawProfile("""{"schemaVersion":99,"selectedVersionId":"a"}""")
            val result = store.load()
            assertEquals(99, assertIs<ProfileLoadResult.NewerSchema>(result).foundVersion)
        } finally {
            cleanup()
        }
    }

    @Test
    fun nullSelectionRoundTrips() = runTest {
        val store = freshStore()
        try {
            store.save(Profile(Profile.CURRENT_SCHEMA_VERSION, null))
            val loaded = assertIs<ProfileLoadResult.Loaded>(store.load())
            assertNull(loaded.profile.selectedVersionId)
        } finally {
            cleanup()
        }
    }
}
