package com.example.ottapp.server.feature.auth

import com.example.ottapp.server.data.auth.AuthRepository

class RegisterUseCase(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(request: RegisterRequest): AuthResponse {
        val displayName = request.displayName.trim()
        val email = request.email.trim().lowercase()
        val password = request.password

        if (displayName.isBlank()) {
            throw AuthValidationException(
                code = "INVALID_DISPLAY_NAME",
                message = "displayName is required",
            )
        }
        if (!EMAIL_REGEX.matches(email)) {
            throw AuthValidationException(
                code = "INVALID_EMAIL",
                message = "email must be a valid address",
            )
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            throw AuthValidationException(
                code = "INVALID_PASSWORD",
                message = "password must be at least $MIN_PASSWORD_LENGTH characters",
            )
        }
        if (authRepository.findUserByEmail(email) != null) {
            throw AuthConflictException(
                code = "EMAIL_TAKEN",
                message = "email is already registered",
            )
        }

        val user = authRepository.createUser(
            email = email,
            displayName = displayName,
            password = password,
        )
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

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
