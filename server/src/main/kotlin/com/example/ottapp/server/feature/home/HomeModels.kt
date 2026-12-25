package com.example.ottapp.server.feature.home

import kotlinx.serialization.Serializable

@Serializable
data class HomeResponse(
    val hero: TitleDto?,
    val rails: List<RailDto>,
    val page: Int,
    val totalPages: Int,
)

@Serializable
data class RailDto(
    val id: String,
    val title: String,
    val items: List<TitleDto>,
)

@Serializable
data class TitleDto(
    val id: Int,
    val mediaType: String,
    val name: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
)

@Serializable
data class TitleDetailDto(
    val id: Int,
    val mediaType: String,
    val name: String,
    val overview: String,
    val tagline: String = "",
    val releaseYear: String = "",
    val runtimeMinutes: Int? = null,
    val voteAverage: Double = 0.0,
    val genres: List<String> = emptyList(),
    val status: String = "",
    val numberOfSeasons: Int? = null,
    val numberOfEpisodes: Int? = null,
    val posterUrl: String?,
    val backdropUrl: String?,
    val related: List<TitleDto> = emptyList(),
)

@Serializable
data class ApiErrorResponse(
    val code: String,
    val message: String,
)

object MediaTypeDto {
    const val MOVIE = "MOVIE"
    const val SERIES = "SERIES"
}
