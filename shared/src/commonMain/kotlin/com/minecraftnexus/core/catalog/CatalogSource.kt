package com.minecraftnexus.core.catalog

/**
 * Supplies the version catalog.
 *
 * The only implementation in this milestone is an offline fixture. A future
 * manifest adapter implements the same interface; nothing above core may assume
 * which one it is talking to.
 */
interface CatalogSource {
    fun list(): VersionCatalog
}
