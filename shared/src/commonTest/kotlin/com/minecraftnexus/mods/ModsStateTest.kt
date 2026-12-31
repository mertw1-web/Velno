package com.minecraftnexus.mods

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModsStateTest {

    private fun presenter(api: ModrinthService = ModrinthApi(HttpClient(CIO))): ModsPresenter =
        ModsPresenter(api)

    private class FakeApi(
        val response: ModrinthSearchResponse = ModrinthSearchResponse(),
        val failure: Exception? = null,
    ) : ModrinthService {
        val calls = mutableListOf<Triple<String, String?, String?>>()
        override suspend fun search(
            query: String,
            minecraftVersion: String?,
            loader: String?,
            offset: Int,
            limit: Int,
        ): ModrinthSearchResponse {
            calls += Triple(query, minecraftVersion, loader)
            failure?.let { throw it }
            return response
        }
    }

    private fun hit(id: String, title: String) = ModrinthHit(
        projectId = id,
        title = title,
        description = "desc",
        author = "author",
        downloads = 1000,
        versions = listOf("1.21.4"),
    )

    @Test
    fun initialStateIsIdle() = runTest {
        val state = presenter().state.value

        assertEquals("", state.query)
        assertNull(state.minecraftVersion)
        assertNull(state.loader)
        assertTrue(state.results.isEmpty())
        assertFalse(state.isLoading)
        assertFalse(state.hasSearched)
        assertNull(state.error)
    }

    @Test
    fun settersUpdateState() = runTest {
        val p = presenter()
        p.setQuery("sodium")
        p.setMinecraftVersion("1.21.4")
        p.setLoader("fabric")

        val state = p.state.value
        assertEquals("sodium", state.query)
        assertEquals("1.21.4", state.minecraftVersion)
        assertEquals("fabric", state.loader)
    }

    @Test
    fun sodiumSearchReturnsHitsAndPassesQueryAndFilters() = runTest {
        val api = FakeApi(
            response = ModrinthSearchResponse(
                hits = listOf(hit("AANobbMI", "Sodium")),
                totalHits = 1,
                offset = 0,
                limit = 20,
            ),
        )
        val p = presenter(api)
        p.setQuery("Sodium")
        p.setMinecraftVersion("1.21.4")
        p.setLoader("fabric")
        p.search()

        assertEquals(listOf<Triple<String, String?, String?>>(Triple("Sodium", "1.21.4", "fabric")), api.calls)
        val state = p.state.value
        assertFalse(state.isLoading)
        assertTrue(state.hasSearched)
        assertNull(state.error)
        assertEquals(1, state.results.size)
        assertEquals("Sodium", state.results[0].title)
        assertEquals(1, state.totalHits)
        assertFalse(state.hasMore)
    }

    @Test
    fun networkFailureSurfacesErrorAndKeepsNoResults() = runTest {
        val api = FakeApi(failure = IllegalStateException("Connection refused"))
        val p = presenter(api)
        p.setQuery("Sodium")
        p.search()

        val state = p.state.value
        assertFalse(state.isLoading)
        assertTrue(state.hasSearched)
        assertEquals("Connection refused", state.error)
        assertTrue(state.results.isEmpty())
    }

    @Test
    fun retryAfterFailureClearsErrorAndShowsResults() = runTest {
        var shouldFail = true
        var calls = 0
        val api = object : ModrinthService {
            override suspend fun search(
                query: String,
                minecraftVersion: String?,
                loader: String?,
                offset: Int,
                limit: Int,
            ): ModrinthSearchResponse {
                calls++
                if (shouldFail) throw IllegalStateException("offline")
                return ModrinthSearchResponse(hits = listOf(hit("AANobbMI", "Sodium")), totalHits = 1)
            }
        }
        val p = presenter(api)
        p.setQuery("Sodium")
        p.search()
        assertEquals("offline", p.state.value.error)

        shouldFail = false
        p.refresh()
        assertEquals(2, calls)
        assertNull(p.state.value.error)
        assertEquals(1, p.state.value.results.size)
    }

    @Test
    fun emptyResultIsDistinctFromError() = runTest {
        val p = presenter(FakeApi(response = ModrinthSearchResponse(hits = emptyList(), totalHits = 0)))
        p.setQuery("zzzz-no-such-mod")
        p.search()

        val state = p.state.value
        assertTrue(state.hasSearched)
        assertNull(state.error)
        assertTrue(state.results.isEmpty())
    }

    @Test
    fun paginationAppendsResultsAndTracksHasMore() = runTest {
        val api = object : ModrinthService {
            override suspend fun search(
                query: String,
                minecraftVersion: String?,
                loader: String?,
                offset: Int,
                limit: Int,
            ): ModrinthSearchResponse {
                val page = if (offset == 0) listOf(hit("a", "A"), hit("b", "B")) else listOf(hit("c", "C"))
                return ModrinthSearchResponse(hits = page, totalHits = 3, offset = offset)
            }
        }
        val p = presenter(api)
        p.search()
        assertTrue(p.state.value.hasMore)
        assertEquals(2, p.state.value.results.size)

        p.loadMore()
        assertEquals(3, p.state.value.results.size)
        assertFalse(p.state.value.hasMore)
    }
}