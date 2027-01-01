package com.minecraftnexus.mods

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ModsState(
    val query: String = "",
    val minecraftVersion: String? = null,
    val loader: String? = null,
    val sort: ModSort = ModSort.RELEVANCE,
    val results: List<ModrinthHit> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val error: String? = null,
    val offset: Int = 0,
    val totalHits: Int = 0,
    val hasMore: Boolean = false,
    /** Popular mods for the discovery row; fetched once and cached in the presenter. */
    val popular: List<ModrinthHit> = emptyList(),
    val popularLoaded: Boolean = false,
    /** Mod details overlay: null when closed. */
    val detailId: String? = null,
    val detail: ModrinthProject? = null,
    val detailVersions: List<ModrinthVersion> = emptyList(),
    val detailLoading: Boolean = false,
    val detailError: String? = null,
)

class ModsPresenter(private val api: ModrinthService) {
    private val _state = MutableStateFlow(ModsState())
    val state: StateFlow<ModsState> = _state.asStateFlow()

    private var requestGeneration = 0
    private var detailGeneration = 0
    private var popularRequested = false

    /** True when the user is actively narrowing the catalog (query or filters). */
    val isFiltering: Boolean
        get() = _state.value.let {
            it.query.isNotBlank() || it.minecraftVersion != null || it.loader != null
        }

    fun setQuery(value: String) {
        _state.value = _state.value.copy(query = value)
    }

    fun setMinecraftVersion(value: String?) {
        _state.value = _state.value.copy(minecraftVersion = value)
    }

    fun setLoader(value: String?) {
        _state.value = _state.value.copy(loader = value)
    }

    fun setSort(value: ModSort) {
        _state.value = _state.value.copy(sort = value)
    }

    suspend fun search() {
        val generation = ++requestGeneration
        val current = _state.value
        _state.value = current.copy(
            isLoading = true,
            error = null,
            offset = 0,
            results = emptyList(),
            hasMore = false,
        )
        try {
            val resp = api.search(
                query = current.query,
                minecraftVersion = current.minecraftVersion,
                loader = current.loader,
                offset = 0,
                sort = current.sort,
            )
            if (generation != requestGeneration) return
            _state.value = _state.value.copy(
                isLoading = false,
                hasSearched = true,
                results = resp.hits,
                offset = resp.hits.size,
                totalHits = resp.totalHits,
                hasMore = resp.hits.size < resp.totalHits,
                error = null,
            )
        } catch (e: CancellationException) {
            if (generation == requestGeneration) {
                _state.value = _state.value.copy(isLoading = false)
            }
            throw e
        } catch (e: Exception) {
            if (generation != requestGeneration) return
            _state.value = _state.value.copy(
                isLoading = false,
                hasSearched = true,
                error = e.message ?: "Network error",
            )
        }
    }

    /** Loads the popular strip once; failures are silent because search still works without it. */
    suspend fun loadPopular() {
        if (popularRequested) return
        popularRequested = true
        try {
            val resp = api.search(query = "", offset = 0, limit = 6, sort = ModSort.DOWNLOADS)
            _state.value = _state.value.copy(popular = resp.hits, popularLoaded = true)
        } catch (e: CancellationException) {
            popularRequested = false
            throw e
        } catch (e: Exception) {
            popularRequested = false
            _state.value = _state.value.copy(popularLoaded = false)
        }
    }

    suspend fun loadMore() {
        val current = _state.value
        if (current.isLoading || !current.hasMore) return
        _state.value = current.copy(isLoading = true, error = null)
        try {
            val resp = api.search(
                query = current.query,
                minecraftVersion = current.minecraftVersion,
                loader = current.loader,
                offset = current.offset,
                sort = current.sort,
            )
            _state.value = _state.value.copy(
                isLoading = false,
                results = current.results + resp.hits,
                offset = current.offset + resp.hits.size,
                totalHits = resp.totalHits,
                hasMore = current.offset + resp.hits.size < resp.totalHits,
            )
        } catch (e: CancellationException) {
            _state.value = _state.value.copy(isLoading = false)
            throw e
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isLoading = false,
                error = e.message ?: "Network error",
            )
        }
    }

    suspend fun refresh() = search()

    /** Opens the details overlay for [hit] and loads its project + versions. */
    suspend fun openProject(hit: ModrinthHit) {
        val generation = ++detailGeneration
        _state.value = _state.value.copy(
            detailId = hit.projectId,
            detail = null,
            detailVersions = emptyList(),
            detailLoading = true,
            detailError = null,
        )
        try {
            val project = api.project(hit.projectId)
            val versions = try {
                api.versions(hit.projectId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
            if (generation != detailGeneration) return
            _state.value = _state.value.copy(
                detail = project,
                detailVersions = versions,
                detailLoading = false,
            )
        } catch (e: CancellationException) {
            if (generation == detailGeneration) {
                _state.value = _state.value.copy(detailLoading = false)
            }
            throw e
        } catch (e: Exception) {
            if (generation != detailGeneration) return
            _state.value = _state.value.copy(
                detailLoading = false,
                detailError = e.message ?: "Network error",
            )
        }
    }

    fun closeProject() {
        detailGeneration++
        _state.value = _state.value.copy(
            detailId = null,
            detail = null,
            detailVersions = emptyList(),
            detailLoading = false,
            detailError = null,
        )
    }
}
