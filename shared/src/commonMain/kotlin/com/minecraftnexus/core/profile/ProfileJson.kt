package com.minecraftnexus.core.profile

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Single, shared JSON representation of [Profile].
 *
 * Both hosts use this so the on-disk format, corruption detection and schema
 * versioning cannot drift between Android and Windows. Hosts only do file I/O.
 */
object ProfileJson {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /** Serialize for writing. Always uses [Profile.CURRENT_SCHEMA_VERSION]. */
    fun encode(profile: Profile): String =
        json.encodeToString(Profile.serializer(), profile.copy(schemaVersion = Profile.CURRENT_SCHEMA_VERSION))

    /**
     * Interpret raw file text.
     *
     * A newer schema is reported before full decoding so an unexpected field layout
     * in a future format is never misread as corruption.
     */
    fun decode(text: String): ProfileLoadResult {
        val root: JsonObject = try {
            json.parseToJsonElement(text).jsonObject
        } catch (e: Exception) {
            return ProfileLoadResult.Corrupt
        }

        // A schemaVersion that is an object, array or a string is not a valid
        // version declaration; report it as Corrupt rather than letting
        // jsonPrimitive throw and surface as Unavailable at the store layer.
        val declaredVersion = try {
            root["schemaVersion"]?.jsonPrimitive?.intOrNull
        } catch (e: IllegalArgumentException) {
            null
        } ?: return ProfileLoadResult.Corrupt

        if (declaredVersion > Profile.CURRENT_SCHEMA_VERSION) {
            return ProfileLoadResult.NewerSchema(declaredVersion)
        }
        if (declaredVersion < 1) {
            return ProfileLoadResult.Corrupt
        }

        val profile = try {
            json.decodeFromJsonElement(Profile.serializer(), root)
        } catch (e: Exception) {
            return ProfileLoadResult.Corrupt
        }
        return ProfileLoadResult.Loaded(profile)
    }
}
