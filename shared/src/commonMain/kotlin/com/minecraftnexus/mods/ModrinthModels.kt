package com.minecraftnexus.mods

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ModrinthSearchResponse(
    val hits: List<ModrinthHit> = emptyList(),
    val offset: Int = 0,
    val limit: Int = 0,
    @SerialName("total_hits") val totalHits: Int = 0,
)

@Serializable
data class ModrinthHit(
    @SerialName("project_id") val projectId: String,
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    val author: String = "",
    val icon: String? = null,
    @SerialName("icon_url") val iconUrl: String? = null,
    val downloads: Long = 0,
    val versions: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    @SerialName("display_categories") val displayCategories: List<String> = emptyList(),
) {
    val iconLink: String? get() = iconUrl ?: icon
    val tags: List<String> get() = if (displayCategories.isNotEmpty()) displayCategories else categories
}

@Serializable
data class ModrinthProject(
    val id: String = "",
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    @SerialName("body") val body: String = "",
    @SerialName("icon_url") val iconUrl: String? = null,
    @SerialName("downloads") val downloads: Long = 0,
    @SerialName("version_ids") val versionIds: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    @SerialName("loaders") val loaders: List<String> = emptyList(),
    @SerialName("game_versions") val gameVersions: List<String> = emptyList(),
    @SerialName("project_type") val projectType: String = "mod",
    @SerialName("source_url") val sourceUrl: String? = null,
    @SerialName("issues_url") val issuesUrl: String? = null,
    @SerialName("wiki_url") val wikiUrl: String? = null,
    @SerialName("discord_url") val discordUrl: String? = null,
    @SerialName("modrinth_url") val modrinthUrl: String? = null,
    @SerialName("gallery") val gallery: List<ModrinthGalleryImage> = emptyList(),
)

@Serializable
data class ModrinthGalleryImage(
    val url: String = "",
    val featured: Boolean = false,
    val title: String? = null,
)

@Serializable
data class ModrinthVersion(
    val id: String = "",
    val name: String = "",
    @SerialName("version_number") val versionNumber: String = "",
    @SerialName("game_versions") val gameVersions: List<String> = emptyList(),
    val loaders: List<String> = emptyList(),
    @SerialName("date_published") val datePublished: String = "",
    @SerialName("downloads") val downloads: Long = 0,
    val files: List<ModrinthFile> = emptyList(),
)

@Serializable
data class ModrinthFile(
    val filename: String = "",
    val url: String = "",
    @SerialName("primary") val primary: Boolean = false,
    @SerialName("size") val size: Long = 0,
)

/** Modrinth v2 search sorting options. */
enum class ModSort(val apiValue: String, val label: String) {
    RELEVANCE("relevance", "Relevance"),
    DOWNLOADS("downloads", "Most downloaded"),
    UPDATED("updated", "Recently updated"),
    NEWEST("newest", "Newest"),
}

/** Loader identifiers accepted by the Modrinth API. */
enum class ModLoader(val apiValue: String, val label: String) {
    FABRIC("fabric", "Fabric"),
    FORGE("forge", "Forge"),
    NEOFORGE("neoforge", "NeoForge"),
    QUILT("quilt", "Quilt"),
}
