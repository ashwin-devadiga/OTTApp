package com.example.ottapp.core.domain.model

data class HomePage(
    val hero: Title?,
    val rails: List<Rail>,
    val page: Int,
    val totalPages: Int,
)
