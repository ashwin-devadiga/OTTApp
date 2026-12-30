package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.UserSession

class RegisterUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        displayName: String,
        email: String,
        password: String,
    ): Result<UserSession> =
        authRepository.register(
            displayName = displayName,
            email = email,
            password = password,
        )
}
