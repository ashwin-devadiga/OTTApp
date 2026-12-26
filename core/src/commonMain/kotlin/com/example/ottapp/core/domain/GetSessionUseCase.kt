package com.example.ottapp.core.domain

import com.example.ottapp.core.domain.model.UserSession

class GetSessionUseCase(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): UserSession? = authRepository.getSession()
}
