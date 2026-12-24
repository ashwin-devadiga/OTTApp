package com.example.ottapp.core.domain

sealed interface AppError {
    data object Network : AppError
    data object Unauthorized : AppError
    data class Validation(val message: String) : AppError
    data class Unknown(val message: String) : AppError
}
