package com.example.ottapp.core.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class HomeResponseDto(
    val hero: TitleDto?,
    val movies: List<TitleDto> = emptyList(),
    val series: List<TitleDto> = emptyList(),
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
data class ApiErrorDto(
    val code: String = "",
    val message: String = "",
)
