package com.minecraftnexus.ui

import com.minecraftnexus.core.settings.AccentColor
import com.minecraftnexus.core.settings.FileSettingsStore
import com.minecraftnexus.core.settings.InMemorySettingsStore
import com.minecraftnexus.core.settings.VelnoSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsPresenterTest {

    @Test
    fun defaultsAreSensible() = runTest {
        val p = SettingsPresenter(InMemorySettingsStore())
        p.start()
        assertEquals(AccentColor.PURPLE_BLUE, p.state.value.accent)
        assertEquals(VelnoSettings.DEFAULT_MEMORY_MB, p.state.value.memoryMb)
        assertTrue(p.state.value.showSnapshots)
        assertFalse(p.state.value.reduceMotion)
    }

    @Test
    fun changesArePersisted() = runTest {
        val store = InMemorySettingsStore()
        val p = SettingsPresenter(store)
        p.start()
        p.setAccent(AccentColor.ELECTRIC_BLUE)
        p.setShowSnapshots(false)

        val reloaded = SettingsPresenter(store)
        reloaded.start()
        assertEquals(AccentColor.ELECTRIC_BLUE, reloaded.state.value.accent)
        assertFalse(reloaded.state.value.showSnapshots)
    }

    @Test
    fun memoryIsClampedAndStepped() = runTest {
        val p = SettingsPresenter(InMemorySettingsStore())
        p.start()
        assertEquals(1024, p.setMemoryMb(10))
        assertEquals(16384, p.setMemoryMb(99_999))
        assertEquals(2048, p.setMemoryMb(2100))
        assertEquals(2048, p.state.value.memoryMb)
    }

    @Test
    fun fileStoreRoundTripsAndFallsBackOnGarbage() = runTest {
        var stored: String? = null
        val store = FileSettingsStore(readText = { stored }, writeText = { stored = it })

        store.save(VelnoSettings(accent = AccentColor.VIOLET, memoryMb = 4096))
        assertEquals(AccentColor.VIOLET, store.load().accent)
        assertEquals(4096, store.load().memoryMb)

        stored = "{not json"
        assertEquals(VelnoSettings(), store.load())
    }
}