package com.example.ottapp.core.domain

class ClearSessionUseCase(
    private val authRepository: AuthRepository,
) {
    operator fun invoke() {
        authRepository.clearSession()
    }
}
