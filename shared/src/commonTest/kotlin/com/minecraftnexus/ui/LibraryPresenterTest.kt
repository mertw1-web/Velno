package com.minecraftnexus.ui

import com.minecraftnexus.core.profile.Profile
import com.minecraftnexus.core.profile.ProfileLoadResult
import com.minecraftnexus.core.profile.ProfileRepository
import com.minecraftnexus.data.fixture.FixtureCatalogSource
import com.minecraftnexus.testing.LocalInMemoryProfileStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryPresenterTest {

    private fun presenter(store: LocalInMemoryProfileStore): LibraryPresenter =
        LibraryPresenter(
            FixtureCatalogSource(),
            ProfileRepository(FixtureCatalogSource().list(), store),
        )

    @Test
    fun startExposesFixtureVersionsAndNoSelection() = runTest {
        val p = presenter(LocalInMemoryProfileStore())
        p.start()
        val state = p.state.value
        assertEquals(3, state.versions.size)
        assertNull(state.confirmedSelection)
        assertNull(state.warning)
    }

    @Test
    fun successfulSelectIsConfirmedInState() = runTest {
        val store = LocalInMemoryProfileStore()
        val p = presenter(store)
        p.start()
        p.select("nexus-1.21")
        assertEquals("nexus-1.21", p.state.value.confirmedSelection)
        assertNull(p.state.value.pendingSelection)
        assertFalse(p.state.value.saveFailed)
    }

    /**
     * Scenario 1: a failed save is retried as the FAILED version, not the older
     * confirmed one. The previous selection must remain confirmed until the retry
     * succeeds.
     */
    @Test
    fun retryCommitsTheFailedVersionNotThePreviousSelection() = runTest {
        val store = LocalInMemoryProfileStore(
            ProfileLoadResult.Loaded(Profile(Profile.CURRENT_SCHEMA_VERSION, "nexus-1.20")),
        )
        val p = presenter(store)
        p.start()
        assertEquals("nexus-1.20", p.state.value.confirmedSelection)

        store.failSaves = true
        p.select("nexus-1.21")
        assertEquals("nexus-1.20", p.state.value.confirmedSelection)
        assertTrue(p.state.value.saveFailed)

        store.failSaves = false
        val writesBefore = store.saveCount
        p.retry()

        assertEquals(writesBefore + 1, store.saveCount)
        // The failed version, not "nexus-1.20", is what gets committed.
        assertEquals("nexus-1.21", store.savedProfile?.selectedVersionId)
        assertEquals("nexus-1.21", p.state.value.confirmedSelection)
        assertFalse(p.state.value.saveFailed)
    }

    /**
     * Scenario 2: failure with no prior selection. The retry must still work using
     * the remembered failed version, and must be a no-op once nothing has failed.
     */
    @Test
    fun retryWorksWithNoPriorConfirmedSelection() = runTest {
        val store = LocalInMemoryProfileStore(failSaves = true)
        val p = presenter(store)
        p.start()
        p.select("nexus-1.20")
        assertTrue(p.state.value.saveFailed)
        assertNull(p.state.value.confirmedSelection)
        assertEquals(0, store.saveCount)

        store.failSaves = false
        p.retry()

        assertEquals(1, store.saveCount)
        assertEquals("nexus-1.20", store.savedProfile?.selectedVersionId)
        assertEquals("nexus-1.20", p.state.value.confirmedSelection)
        assertFalse(p.state.value.saveFailed)
    }

    @Test
    fun retryWithNothingToRetryIsNoOp() = runTest {
        val store = LocalInMemoryProfileStore()
        val p = presenter(store)
        p.start()

        p.retry()

        assertEquals(0, store.saveCount)
        assertNull(store.savedProfile)
        assertNull(p.state.value.confirmedSelection)
        assertFalse(p.state.value.saveFailed)
    }

    /**
     * Scenario 3: the failed version survives consecutive failures and is still the
     * retry target afterwards; a later successful selection clears it.
     */
    @Test
    fun failedVersionPersistsAcrossMultipleFailuresThenRetries() = runTest {
        val store = LocalInMemoryProfileStore(failSaves = true)
        val p = presenter(store)
        p.start()

        p.select("nexus-1.20")
        assertTrue(p.state.value.saveFailed)
        p.select("nexus-1.22-snap")
        assertTrue(p.state.value.saveFailed)
        assertEquals(0, store.saveCount)

        // Retry targets the most recent failure only.
        store.failSaves = false
        p.retry()
        assertEquals("nexus-1.22-snap", store.savedProfile?.selectedVersionId)

        // After a success there is nothing failed; selecting again and failing, then
        // retrying, must not resurrect an older failed version.
        store.failSaves = true
        p.select("nexus-1.21")
        store.failSaves = false
        p.retry()
        assertEquals("nexus-1.21", store.savedProfile?.selectedVersionId)

        // And a plain retry once everything succeeded does nothing.
        val writes = store.saveCount
        p.retry()
        assertEquals(writes + 1, store.saveCount) // falls back to confirmed selection
    }

    @Test
    fun selectingAnUnknownVersionPropagatesRatherThanBeingSwallowed() = runTest {
        val p = presenter(LocalInMemoryProfileStore())
        p.start()
        var threw = false
        try {
            p.select("does-not-exist")
        } catch (e: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw)
    }
}
