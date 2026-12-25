package com.example.ottapp.core.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class HomeResponseDto(
    val hero: TitleDto? = null,
    val rails: List<RailDto> = emptyList(),
    val page: Int = 1,
    val totalPages: Int = 1,
)

@Serializable
data class RailDto(
    val id: String,
    val title: String,
    val items: List<TitleDto> = emptyList(),
)

@Serializable
data class TitleDto(
    val id: Int,
    val mediaType: String,
    val name: String,
    val overview: String = "",
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
)

@Serializable
data class TitleDetailDto(
    val id: Int,
    val mediaType: String,
    val name: String,
    val overview: String = "",
    val tagline: String = "",
    val releaseYear: String = "",
    val runtimeMinutes: Int? = null,
    val voteAverage: Double = 0.0,
    val genres: List<String> = emptyList(),
    val status: String = "",
    val numberOfSeasons: Int? = null,
    val numberOfEpisodes: Int? = null,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val related: List<TitleDto> = emptyList(),
)

@Serializable
data class ApiErrorDto(
    val code: String = "",
    val message: String = "",
)
