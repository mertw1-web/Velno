package com.minecraftnexus.core.catalog

import kotlinx.serialization.Serializable

/**
 * A version entry shown in the library.
 *
 * [id] is an opaque, stable identifier. In the fixture milestone these are synthetic;
 * a later manifest adapter must map real version IDs onto the same contract.
 */
@Serializable
data class VersionSummary(
    val id: String,
    val name: String,
    val releaseChannel: ReleaseChannel,
)

@Serializable
enum class ReleaseChannel {
    RELEASE,
    SNAPSHOT,
    OLD,
}
