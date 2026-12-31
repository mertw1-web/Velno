package com.minecraftnexus.data.fixture

import com.minecraftnexus.core.catalog.CatalogSource
import com.minecraftnexus.core.catalog.ReleaseChannel
import com.minecraftnexus.core.catalog.VersionCatalog
import com.minecraftnexus.core.catalog.VersionSummary

/**
 * Offline catalog of three invented versions.
 *
 * These are synthetic placeholders, not real Minecraft releases. They exist to
 * exercise the picker without network access or game files.
 */
class FixtureCatalogSource : CatalogSource {
    override fun list(): VersionCatalog = VersionCatalog(
        listOf(
            VersionSummary("mc-1.21.4", "Minecraft 1.21.4", ReleaseChannel.RELEASE),
            VersionSummary("mc-1.20.6", "Minecraft 1.20.6", ReleaseChannel.RELEASE),
            VersionSummary("mc-1.21.5-snap", "Minecraft 1.21.5 Snapshot", ReleaseChannel.SNAPSHOT),
        ),
    )
}
