package com.example.ottapp.server.feature.home

import kotlinx.serialization.Serializable

@Serializable
data class HomeResponse(
    val hero: TitleDto?,
    val movies: List<TitleDto>,
    val series: List<TitleDto>,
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
data class ApiErrorResponse(
    val code: String,
    val message: String,
)

object MediaTypeDto {
    const val MOVIE = "MOVIE"
    const val SERIES = "SERIES"
}
