package com.minecraftnexus.mods

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlinx.serialization.json.Json

interface ModrinthService {
    suspend fun search(
        query: String,
        minecraftVersion: String? = null,
        loader: String? = null,
        offset: Int = 0,
        limit: Int = 20,
        sort: ModSort = ModSort.RELEVANCE,
    ): ModrinthSearchResponse

    /** Full project details for the mod details screen. */
    suspend fun project(idOrSlug: String): ModrinthProject = ModrinthProject()

    /** Published versions for the mod details screen. */
    suspend fun versions(idOrSlug: String): List<ModrinthVersion> = emptyList()
}

class ModrinthApi(private val client: HttpClient) : ModrinthService {
    override suspend fun search(
        query: String,
        minecraftVersion: String?,
        loader: String?,
        offset: Int,
        limit: Int,
        sort: ModSort,
    ): ModrinthSearchResponse {
        val facets = buildList {
            add(listOf("project_type:mod"))
            if (!minecraftVersion.isNullOrBlank()) add(listOf("versions:$minecraftVersion"))
            if (!loader.isNullOrBlank()) add(listOf("categories:$loader"))
        }
        return client.get("https://api.modrinth.com/v2/search") {
            header("User-Agent", USER_AGENT)
            parameter("query", query)
            parameter("offset", offset)
            parameter("limit", limit)
            parameter("index", sort.apiValue)
            parameter(
                "facets",
                Json.encodeToString(kotlinx.serialization.serializer<List<List<String>>>(), facets),
            )
        }.body()
    }

    override suspend fun project(idOrSlug: String): ModrinthProject =
        client.get("https://api.modrinth.com/v2/project/$idOrSlug") {
            header("User-Agent", USER_AGENT)
        }.body()

    override suspend fun versions(idOrSlug: String): List<ModrinthVersion> =
        client.get("https://api.modrinth.com/v2/project/$idOrSlug/version") {
            header("User-Agent", USER_AGENT)
            parameter("limit", 12)
        }.body()

    fun close() = client.close()

    companion object {
        /** Modrinth asks clients to identify themselves with a descriptive User-Agent. */
        const val USER_AGENT = "Velno/0.1.0 (velno-launcher)"
    }
}
