package com.example.ottapp.server.feature.auth

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val displayName: String,
    val email: String,
    val password: String,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class AuthUserDto(
    val id: String,
    val email: String,
    val displayName: String,
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: AuthUserDto,
)
