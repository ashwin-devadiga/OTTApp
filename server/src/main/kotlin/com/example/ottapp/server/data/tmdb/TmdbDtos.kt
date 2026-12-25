package com.example.ottapp.server.data.tmdb

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbConfigurationResponse(
    val images: TmdbImagesConfiguration,
)

@Serializable
data class TmdbImagesConfiguration(
    @SerialName("secure_base_url") val secureBaseUrl: String,
)

@Serializable
data class TmdbPagedResponse(
    val results: List<TmdbMediaItem> = emptyList(),
)

@Serializable
data class TmdbMediaItem(
    val id: Int,
    @SerialName("media_type") val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
)

@Serializable
data class TmdbTitleDetailResponse(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    val tagline: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
)
