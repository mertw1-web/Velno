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

    private fun presenter(): ModsPresenter =
        ModsPresenter(ModrinthApi(HttpClient(CIO)))

    @Test
    fun initialStateIsIdle() = runTest {
        val state = presenter().state.value

        assertEquals("", state.query)
        assertNull(state.minecraftVersion)
        assertNull(state.loader)
        assertTrue(state.results.isEmpty())
        assertFalse(state.isLoading)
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
}