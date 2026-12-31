package com.minecraftnexus.mods

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ModsState(
    val query: String = "",
    val minecraftVersion: String? = null,
    val loader: String? = null,
    val results: List<ModrinthHit> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val error: String? = null,
    val offset: Int = 0,
    val totalHits: Int = 0,
    val hasMore: Boolean = false,
)

class ModsPresenter(private val api: ModrinthService) {
    private val _state = MutableStateFlow(ModsState())
    val state: StateFlow<ModsState> = _state.asStateFlow()

    private var requestGeneration = 0

    fun setQuery(value: String) {
        _state.value = _state.value.copy(query = value)
    }

    fun setMinecraftVersion(value: String?) {
        _state.value = _state.value.copy(minecraftVersion = value)
    }

    fun setLoader(value: String?) {
        _state.value = _state.value.copy(loader = value)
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
}