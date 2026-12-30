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
            VersionSummary("nexus-1.20", "Velno 1.20", ReleaseChannel.RELEASE),
            VersionSummary("nexus-1.21", "Velno 1.21", ReleaseChannel.RELEASE),
            VersionSummary("nexus-1.22-snap", "Velno 1.22 Snapshot", ReleaseChannel.SNAPSHOT),
        ),
    )
}
