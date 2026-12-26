package com.example.ottapp.core.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    val displayName: String,
    val email: String,
    val password: String,
)

@Serializable
data class LoginRequestDto(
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
data class AuthResponseDto(
    val token: String,
    val user: AuthUserDto,
)
