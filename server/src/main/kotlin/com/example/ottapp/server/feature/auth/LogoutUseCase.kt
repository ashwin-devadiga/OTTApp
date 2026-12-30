package com.example.ottapp.server.feature.auth

import com.example.ottapp.server.data.auth.AuthRepository

class LogoutUseCase(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(bearerToken: String?) {
        val token = bearerToken
            ?.removePrefix("Bearer ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return
        authRepository.deleteSession(token)
    }
}
