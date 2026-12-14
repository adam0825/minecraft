package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class ModrinthSearchResponse(
    val hits: List<ModrinthHit> = emptyList(),
    @Json(name = "total_hits") val totalHits: Int = 0
)

@JsonClass(generateAdapter = true)
data class ModrinthHit(
    @Json(name = "project_id") val projectId: String,
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    val author: String = "",
    val categories: List<String> = emptyList(),
    val downloads: Int = 0,
    @Json(name = "icon_url") val iconUrl: String? = null,
    val versions: List<String> = emptyList(),
    @Json(name = "project_type") val projectType: String = "mod"
)

@JsonClass(generateAdapter = true)
data class ModrinthVersion(
    val id: String,
    val name: String = "",
    @Json(name = "version_number") val versionNumber: String = "",
    @Json(name = "game_versions") val gameVersions: List<String> = emptyList(),
    val files: List<ModrinthFile> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ModrinthFile(
    val url: String = "",
    val filename: String = "",
    val primary: Boolean = false,
    val size: Long = 0L
)

interface ModrinthApi {
    @GET("search")
    suspend fun searchProjects(
        @Query("query") query: String = "",
        @Query("facets") facets: String? = null,
        @Query("index") index: String = "downloads",
        @Query("limit") limit: Int = 24
    ): ModrinthSearchResponse

    @GET("project/{id}/version")
    suspend fun getProjectVersions(
        @Path("id") projectId: String
    ): List<ModrinthVersion>
}
