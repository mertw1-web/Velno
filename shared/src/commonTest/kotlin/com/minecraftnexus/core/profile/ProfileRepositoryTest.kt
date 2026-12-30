package com.minecraftnexus.core.profile

import com.minecraftnexus.core.catalog.ReleaseChannel
import com.minecraftnexus.core.catalog.VersionCatalog
import com.minecraftnexus.core.catalog.VersionSummary
import com.minecraftnexus.testing.LocalInMemoryProfileStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileRepositoryTest {

    private val catalog = VersionCatalog(
        listOf(
            VersionSummary("a", "A", ReleaseChannel.RELEASE),
            VersionSummary("b", "B", ReleaseChannel.RELEASE),
        ),
    )

    @Test
    fun missingProfileMeansNoSelectionAndNoWarning() = runTest {
        val repo = ProfileRepository(catalog, LocalInMemoryProfileStore())
        assertNull(repo.load())
        assertNull(repo.loadWarning)
    }

    @Test
    fun validProfileRestoresSelection() = runTest {
        val store = LocalInMemoryProfileStore(
            ProfileLoadResult.Loaded(Profile(Profile.CURRENT_SCHEMA_VERSION, "b")),
        )
        val repo = ProfileRepository(catalog, store)
        assertEquals("b", repo.load())
        assertNull(repo.loadWarning)
    }

    @Test
    fun unknownVersionInProfileIsSurfacedAsCorrupt() = runTest {
        val store = LocalInMemoryProfileStore(
            ProfileLoadResult.Loaded(Profile(Profile.CURRENT_SCHEMA_VERSION, "gone")),
        )
        val repo = ProfileRepository(catalog, store)
        assertNull(repo.load())
        assertIs<ProfileRepository.LoadWarning.Corrupt>(repo.loadWarning)
    }

    @Test
    fun corruptAndNewerSchemaAreDistinguished() = runTest {
        val corrupt = ProfileRepository(catalog, LocalInMemoryProfileStore(ProfileLoadResult.Corrupt))
        corrupt.load()
        assertIs<ProfileRepository.LoadWarning.Corrupt>(corrupt.loadWarning)

        val newer = ProfileRepository(catalog, LocalInMemoryProfileStore(ProfileLoadResult.NewerSchema(9)))
        newer.load()
        assertEquals(9, assertIs<ProfileRepository.LoadWarning.NewerSchema>(newer.loadWarning).version)
    }

    @Test
    fun selectPersistsCurrentSchemaVersion() = runTest {
        val store = LocalInMemoryProfileStore()
        val repo = ProfileRepository(catalog, store)
        assertTrue(repo.select("a"))
        assertEquals(Profile.CURRENT_SCHEMA_VERSION, store.savedProfile?.schemaVersion)
        assertEquals("a", store.savedProfile?.selectedVersionId)
        assertEquals("a", repo.selection)
    }

    @Test
    fun failedSaveKeepsPreviousConfirmedSelection() = runTest {
        val store = LocalInMemoryProfileStore(
            ProfileLoadResult.Loaded(Profile(Profile.CURRENT_SCHEMA_VERSION, "a")),
        )
        val repo = ProfileRepository(catalog, store)
        assertEquals("a", repo.load())

        store.failSaves = true
        assertFalse(repo.select("b"))

        // In-memory state must still show the old selection.
        assertEquals("a", repo.selection)

        // The failed write must not have been recorded by the store at all.
        assertEquals(0, store.saveCount)
        assertNull(store.savedProfile)

        // The store's durable state is still the originally loaded profile.
        val reloaded = assertIs<ProfileLoadResult.Loaded>(store.load())
        assertEquals("a", reloaded.profile.selectedVersionId)

        // A fresh repository over the same store sees the old selection too.
        val secondRepo = ProfileRepository(catalog, store)
        assertEquals("a", secondRepo.load())
    }

    @Test
    fun successIncrementsSaveCountAndRecordsProfile() = runTest {
        val store = LocalInMemoryProfileStore()
        val repo = ProfileRepository(catalog, store)
        assertTrue(repo.select("b"))
        assertEquals(1, store.saveCount)
        assertEquals("b", store.savedProfile?.selectedVersionId)
        assertEquals(Profile.CURRENT_SCHEMA_VERSION, store.savedProfile?.schemaVersion)
    }

    @Test
    fun cancellationIsRethrownAndNotReportedAsSaveFailure() = runTest {
        val store = object : ProfileStore {
            override suspend fun load() = ProfileLoadResult.Missing()
            override suspend fun save(profile: Profile): Unit =
                throw kotlinx.coroutines.CancellationException("test cancellation")
        }
        val repo = ProfileRepository(catalog, store)

        var rethrown = false
        try {
            repo.select("a")
        } catch (e: kotlinx.coroutines.CancellationException) {
            rethrown = true
        }

        assertTrue(rethrown, "CancellationException must propagate out of select()")
        assertNull(repo.selection, "A cancelled save must not confirm a selection")
    }

    @Test
    fun nonExceptionThrowablePropagates() = runTest {
        val store = object : ProfileStore {
            override suspend fun load() = ProfileLoadResult.Missing()
            override suspend fun save(profile: Profile): Unit =
                throw AssertionError("errors are not save failures")
        }
        val repo = ProfileRepository(catalog, store)

        var propagated = false
        try {
            repo.select("a")
        } catch (e: AssertionError) {
            propagated = true
        }

        assertTrue(propagated, "Errors must not be silently converted to false")
    }

    @Test
    fun saveFailureIsNotReportedAsSuccess() = runTest {
        val store = LocalInMemoryProfileStore(failSaves = true)
        val repo = ProfileRepository(catalog, store)
        assertFalse(repo.select("a"))
        assertNull(repo.selection)
        assertEquals(0, store.saveCount)
    }

    @Test
    fun rapidSelectionsCannotCommitOutOfOrder() = runTest {
        // Signalled from inside the store: which IDs actually reached save(), and in what order.
        val entered = mutableListOf<String>()
        val firstEntered = CompletableDeferred<String>()
        val releaseFirst = CompletableDeferred<Unit>()
        val secondCoroutineStarted = CompletableDeferred<Unit>()

        val slowStore = object : ProfileStore {
            override suspend fun load() = ProfileLoadResult.Missing()
            override suspend fun save(profile: Profile) {
                val id = requireNotNull(profile.selectedVersionId)
                entered += id
                if (id == "a") {
                    firstEntered.complete(id)
                    // Hold the store so the first write stays in flight.
                    releaseFirst.await()
                }
            }
        }
        val repo = ProfileRepository(catalog, slowStore)

        val first = launch { repo.select("a") }
        // Explicit synchronisation: wait until the first write is physically inside the store.
        assertEquals("a", withTimeout(5_000) { firstEntered.await() })

        // Only now start the competing selection.
        val second = launch {
            secondCoroutineStarted.complete(Unit)
            repo.select("b")
        }
        withTimeout(5_000) { secondCoroutineStarted.await() }

        // The second selection must be blocked behind the first, not inside save().
        assertFalse(second.isCompleted)
        assertEquals(listOf("a"), entered)

        releaseFirst.complete(Unit)
        withTimeout(5_000) { first.join() }
        withTimeout(5_000) { second.join() }

        // Commit order is exactly the request order, and the last confirmed value is "b".
        assertEquals(listOf("a", "b"), entered)
        assertEquals("b", repo.selection)
    }
}
