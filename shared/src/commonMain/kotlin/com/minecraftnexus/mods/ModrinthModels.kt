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
) {
    val iconLink: String? get() = iconUrl ?: icon
}