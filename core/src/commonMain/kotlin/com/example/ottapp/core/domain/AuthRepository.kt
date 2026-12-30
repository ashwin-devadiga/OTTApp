package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.UserSession

interface AuthRepository {
    suspend fun register(
        displayName: String,
        email: String,
        password: String,
    ): Result<UserSession>

    suspend fun login(
        email: String,
        password: String,
    ): Result<UserSession>

    fun getSession(): UserSession?

    fun clearSession()

    suspend fun logout(): Result<Unit>
}
