package com.minecraftnexus.ui

import com.minecraftnexus.core.catalog.CatalogSource
import com.minecraftnexus.core.profile.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Host-agnostic screen logic shared by Android and Windows.
 *
 * A "pending" selection is shown as in-progress and only becomes confirmed once the
 * repository reports the store accepted it.
 */
class LibraryPresenter(
    private val catalogSource: CatalogSource,
    private val repository: ProfileRepository,
) {
    private val catalog = catalogSource.list()

    private val _state = MutableStateFlow(
        LibraryState(versions = catalog.versions, confirmedSelection = null),
    )
    val state: StateFlow<LibraryState> = _state.asStateFlow()

    private var pendingId: String? = null

    /** Switch the active bottom-navigation destination (no persistence involved). */
    fun selectTab(tab: BottomTab) {
        _state.value = _state.value.copy(selectedTab = tab)
    }

    /**
     * The version whose most recent save failed, if any.
     *
     * Retry targets this value so the user never has to re-click the version they
     * chose. It is cleared as soon as any save succeeds.
     */
    private var failedVersionId: String? = null

    suspend fun start() {
        val loaded = repository.load()
        _state.value = _state.value.copy(
            confirmedSelection = loaded,
            warning = repository.loadWarning,
        )
    }

    suspend fun select(versionId: String) {
        if (pendingId != null) return
        pendingId = versionId
        _state.value = _state.value.copy(pendingSelection = versionId, saveFailed = false)

        val saved = try {
            repository.select(versionId)
        } finally {
            // Never leave the presenter stuck in "pending" if the repository throws
            // (for example an unknown version ID).
            pendingId = null
        }

        failedVersionId = if (saved) null else versionId
        _state.value = _state.value.copy(
            confirmedSelection = if (saved) repository.selection else _state.value.confirmedSelection,
            pendingSelection = null,
            saveFailed = !saved,
            warning = repository.loadWarning,
        )
    }

    /**
     * Retry the last failed selection.
     *
     * Falls back to the currently confirmed selection when no attempt has failed,
     * and does nothing when there is neither.
     */
    suspend fun retry() {
        val target = failedVersionId ?: _state.value.confirmedSelection ?: return
        select(target)
    }
}
