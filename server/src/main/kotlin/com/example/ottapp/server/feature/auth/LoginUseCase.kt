package com.example.ottapp.server.feature.auth

import com.example.ottapp.server.data.auth.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(request: LoginRequest): AuthResponse {
        val email = request.email.trim().lowercase()
        val password = request.password
        if (email.isBlank() || password.isBlank()) {
            throw AuthValidationException(
                code = "INVALID_CREDENTIALS",
                message = "email and password are required",
            )
        }

        val user = authRepository.findUserByEmail(email)
            ?: throw AuthUnauthorizedException(
                code = "INVALID_CREDENTIALS",
                message = "email or password is incorrect",
            )

        if (!authRepository.verifyPassword(password, user.passwordHash)) {
            throw AuthUnauthorizedException(
                code = "INVALID_CREDENTIALS",
                message = "email or password is incorrect",
            )
        }

        val session = authRepository.createSession(user.id)
        return AuthResponse(
            token = session.token,
            user = AuthUserDto(
                id = user.id,
                email = user.email,
                displayName = user.displayName,
            ),
        )
    }
}
