package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.UserSession

class LoginUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
    ): Result<UserSession> =
        authRepository.login(
            email = email,
            password = password,
        )
}
