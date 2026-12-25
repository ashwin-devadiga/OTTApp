package com.example.ottapp.core.domain.model

data class TitleDetail(
    val id: Int,
    val mediaType: MediaType,
    val name: String,
    val overview: String,
    val tagline: String,
    val releaseYear: String,
    val runtimeMinutes: Int?,
    val voteAverage: Double,
    val genres: List<String>,
    val status: String,
    val numberOfSeasons: Int?,
    val numberOfEpisodes: Int?,
    val posterUrl: String?,
    val backdropUrl: String?,
    val related: List<Title> = emptyList(),
)
