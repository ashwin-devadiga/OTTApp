package com.example.ottapp.core.domain.model

data class TitleDetail(
    val id: Int,
    val mediaType: MediaType,
    val name: String,
    val overview: String,
    val tagline: String,
    val posterUrl: String?,
    val backdropUrl: String?,
)
