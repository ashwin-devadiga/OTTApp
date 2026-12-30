package com.example.ottapp.core.domain.model

data class UserSession(
    val token: String,
    val userId: String,
    val email: String,
    val displayName: String,
)
