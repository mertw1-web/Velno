package com.minecraftnexus.core.profile

import kotlinx.serialization.Serializable

/**
 * The persisted profile document.
 *
 * [schemaVersion] is written into the JSON so that a future format change can be
 * detected instead of silently misread. Bump it only with a matching migration.
 */
@Serializable
data class Profile(
    val schemaVersion: Int,
    val selectedVersionId: String?,
) {
    companion object {
        /** Current on-disk schema. Files with a higher value are rejected as newer. */
        const val CURRENT_SCHEMA_VERSION: Int = 1

        fun empty(): Profile = Profile(CURRENT_SCHEMA_VERSION, selectedVersionId = null)
    }
}
