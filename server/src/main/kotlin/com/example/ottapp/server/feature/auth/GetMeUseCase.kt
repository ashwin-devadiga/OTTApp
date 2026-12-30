package com.example.ottapp.server.feature.auth

import com.example.ottapp.server.data.auth.AuthRepository

class GetMeUseCase(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(bearerToken: String?): AuthUserDto {
        val token = bearerToken
            ?.removePrefix("Bearer ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: throw AuthUnauthorizedException(
                code = "UNAUTHORIZED",
                message = "Authorization Bearer token is required",
            )

        val session = authRepository.findValidSession(token)
            ?: throw AuthUnauthorizedException(
                code = "UNAUTHORIZED",
                message = "session is invalid or expired",
            )

        val user = authRepository.findUserById(session.userId)
            ?: throw AuthUnauthorizedException(
                code = "UNAUTHORIZED",
                message = "session user was not found",
            )

        return AuthUserDto(
            id = user.id,
            email = user.email,
            displayName = user.displayName,
        )
    }
}
