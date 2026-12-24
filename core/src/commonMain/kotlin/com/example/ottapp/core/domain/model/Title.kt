package com.example.ottapp.core.domain.model

data class Title(
    val id: Int,
    val mediaType: MediaType,
    val name: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
)
