package com.minecraftnexus.core.settings

import kotlinx.serialization.Serializable

@Serializable
enum class AccentColor(val label: String) {
    PURPLE_BLUE("Velno Purple"),
    ELECTRIC_BLUE("Electric Blue"),
    VIOLET("Violet"),
}

/**
 * User preferences owned by Velno itself (not the game profile).
 *
 * These are separate from [com.minecraftnexus.core.profile.Profile] so the profile
 * file format and persistence rules stay unchanged.
 */
@Serializable
data class VelnoSettings(
    val accent: AccentColor = AccentColor.PURPLE_BLUE,
    val reduceMotion: Boolean = false,
    val showSnapshots: Boolean = true,
    val memoryMb: Int = DEFAULT_MEMORY_MB,
) {
    companion object {
        const val MIN_MEMORY_MB = 1024
        const val MAX_MEMORY_MB = 16384
        const val STEP_MB = 512
        const val DEFAULT_MEMORY_MB = 2048

        /** Coerces any value into the supported range on a step boundary. */
        fun normalizeMemoryMb(value: Int): Int {
            val clamped = value.coerceIn(MIN_MEMORY_MB, MAX_MEMORY_MB)
            val steps = Math.round(clamped.toDouble() / STEP_MB)
            return (steps * STEP_MB).toInt().coerceIn(MIN_MEMORY_MB, MAX_MEMORY_MB)
        }
    }
}

interface SettingsStore {
    suspend fun load(): VelnoSettings
    suspend fun save(settings: VelnoSettings)
}

/** Keeps settings for the lifetime of the process; used by tests and as a fallback. */
class InMemorySettingsStore(initial: VelnoSettings = VelnoSettings()) : SettingsStore {
    private var current = initial
    override suspend fun load(): VelnoSettings = current
    override suspend fun save(settings: VelnoSettings) {
        current = settings
    }
}
