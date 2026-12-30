package com.minecraftnexus.core.catalog

/**
 * A validated, immutable list of versions.
 *
 * Construction fails on blank or duplicate IDs so that every consumer can rely on
 * [find] returning at most one entry.
 */
class VersionCatalog(val versions: List<VersionSummary>) {

    init {
        require(versions.isNotEmpty()) { "Catalog must not be empty" }
        require(versions.all { it.id.isNotBlank() }) { "Version IDs must not be blank" }
        val duplicate = versions.groupBy { it.id }.filterValues { it.size > 1 }.keys
        require(duplicate.isEmpty()) { "Duplicate version IDs: ${duplicate.joinToString()}" }
    }

    private val byId: Map<String, VersionSummary> = versions.associateBy { it.id }

    fun find(id: String): VersionSummary? = byId[id]

    fun contains(id: String): Boolean = byId.containsKey(id)

    fun defaultSelection(): VersionSummary = versions.first()
}
