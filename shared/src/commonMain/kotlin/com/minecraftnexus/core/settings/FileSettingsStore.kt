package com.minecraftnexus.core.settings

import kotlinx.serialization.json.Json

/**
 * Settings persisted as one small JSON file. Unknown keys and corrupt contents fall
 * back to defaults rather than failing app startup.
 */
class FileSettingsStore(
    private val readText: () -> String?,
    private val writeText: (String) -> Unit,
) : SettingsStore {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    override suspend fun load(): VelnoSettings {
        val raw = try {
            readText()
        } catch (e: Exception) {
            null
        } ?: return VelnoSettings()
        return try {
            json.decodeFromString(VelnoSettings.serializer(), raw)
        } catch (e: Exception) {
            VelnoSettings()
        }
    }

    override suspend fun save(settings: VelnoSettings) {
        writeText(json.encodeToString(VelnoSettings.serializer(), settings))
    }
}
