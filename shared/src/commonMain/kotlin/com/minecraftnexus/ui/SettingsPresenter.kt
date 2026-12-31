package com.minecraftnexus.ui

import com.minecraftnexus.core.settings.AccentColor
import com.minecraftnexus.core.settings.SettingsStore
import com.minecraftnexus.core.settings.VelnoSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns the persisted Velno preferences. Every setter saves immediately so a switch
 * the user flips survives the next launch (no pretend settings).
 */
class SettingsPresenter(private val store: SettingsStore) {
    private val _state = MutableStateFlow(VelnoSettings())
    val state: StateFlow<VelnoSettings> = _state.asStateFlow()

    private var loaded = false

    suspend fun start() {
        if (loaded) return
        _state.value = store.load()
        loaded = true
    }

    suspend fun setAccent(value: AccentColor) = update { copy(accent = value) }

    suspend fun setReduceMotion(value: Boolean) = update { copy(reduceMotion = value) }

    suspend fun setShowSnapshots(value: Boolean) = update { copy(showSnapshots = value) }

    /** Returns the value actually stored after clamping to the supported range. */
    suspend fun setMemoryMb(value: Int): Int {
        val normalized = VelnoSettings.normalizeMemoryMb(value)
        update { copy(memoryMb = normalized) }
        return normalized
    }

    private suspend fun update(change: VelnoSettings.() -> VelnoSettings) {
        val next = _state.value.change()
        _state.value = next
        store.save(next)
    }
}