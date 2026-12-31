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
    ): ModrinthSearchResponse
}

class ModrinthApi(private val client: HttpClient) : ModrinthService {
    override suspend fun search(
        query: String,
        minecraftVersion: String?,
        loader: String?,
        offset: Int,
        limit: Int,
    ): ModrinthSearchResponse {
        val facets = buildList {
            add(listOf("project_type:mod"))
            if (!minecraftVersion.isNullOrBlank()) add(listOf("versions:$minecraftVersion"))
            if (!loader.isNullOrBlank()) add(listOf("categories:$loader"))
        }
        return client.get("https://api.modrinth.com/v2/search") {
            header("User-Agent", "Velno/0.1.0 (velno-launcher)")
            parameter("query", query)
            parameter("offset", offset)
            parameter("limit", limit)
            parameter(
                "facets",
                Json.encodeToString(kotlinx.serialization.serializer<List<List<String>>>(), facets),
            )
        }.body()
    }

    fun close() = client.close()
}