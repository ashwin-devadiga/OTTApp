package com.example.ottapp.server.data.auth

data class UserRecord(
    val id: String,
    val email: String,
    val displayName: String,
    val passwordHash: String,
    val createdAt: Long,
)

data class SessionRecord(
    val token: String,
    val userId: String,
    val expiresAt: Long,
)
