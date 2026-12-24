package com.example.ottapp.core.domain.model

data class HomeCatalog(
    val hero: Title?,
    val movies: List<Title>,
    val series: List<Title>,
)
