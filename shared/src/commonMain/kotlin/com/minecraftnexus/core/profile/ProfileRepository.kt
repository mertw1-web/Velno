package com.minecraftnexus.core.profile

import com.minecraftnexus.core.catalog.VersionCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Single source of truth for the confirmed selection.
 *
 * Why this class exists: UI events can arrive faster than the disk can commit.
 * Every operation here is serialized on one [Mutex], so a later selection can never
 * finish writing before an earlier one, and [selection] only ever reflects a value
 * the store has already accepted.
 */
class ProfileRepository(
    private val catalog: VersionCatalog,
    private val store: ProfileStore,
) {
    private val mutex = Mutex()

    /** Last selection confirmed by storage. Null means no selection yet. */
    var selection: String? = null
        private set

    /** Non-null when the loaded profile could not be used, for display purposes. */
    var loadWarning: LoadWarning? = null
        private set

    sealed interface LoadWarning {
        data object Corrupt : LoadWarning
        data class NewerSchema(val version: Int) : LoadWarning
        data class Unavailable(val message: String) : LoadWarning
    }

    /**
     * Load the profile once at startup.
     *
     * An unknown version ID in an otherwise valid profile is surfaced as [LoadWarning.Corrupt]
     * so the user explicitly re-selects rather than silently losing their choice.
     */
    suspend fun load(): String? = mutex.withLock {
        when (val result = store.load()) {
            is ProfileLoadResult.Missing -> {
                selection = null
                loadWarning = null
            }
            is ProfileLoadResult.Loaded -> {
                val id = result.profile.selectedVersionId
                if (id == null || catalog.contains(id)) {
                    selection = id
                    loadWarning = null
                } else {
                    selection = null
                    loadWarning = LoadWarning.Corrupt
                }
            }
            ProfileLoadResult.Corrupt -> {
                selection = null
                loadWarning = LoadWarning.Corrupt
            }
            is ProfileLoadResult.NewerSchema -> {
                selection = null
                loadWarning = LoadWarning.NewerSchema(result.foundVersion)
            }
            is ProfileLoadResult.Unavailable -> {
                selection = null
                loadWarning = LoadWarning.Unavailable(result.message)
            }
        }
        selection
    }

    /**
     * Select a version and commit it.
     *
     * @return true only after the store accepted the write. On false the previous
     * confirmed selection is unchanged and may be retried.
     */
    suspend fun select(versionId: String): Boolean = mutex.withLock {
        if (!catalog.contains(versionId)) {
            throw IllegalArgumentException("Unknown version ID: $versionId")
        }
        try {
            store.save(Profile(Profile.CURRENT_SCHEMA_VERSION, selectedVersionId = versionId))
        } catch (cancellation: CancellationException) {
            // Structured concurrency: cancellation is not a save failure and must propagate.
            throw cancellation
        } catch (failure: Exception) {
            // Keep the previous confirmed selection authoritative. Errors (non-Exception
            // Throwables such as OutOfMemoryError) also propagate rather than being masked.
            return@withLock false
        }
        selection = versionId
        loadWarning = null
        true
    }
}
