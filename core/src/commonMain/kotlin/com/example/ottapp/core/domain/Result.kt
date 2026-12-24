package com.example.ottapp.core.domain

/**
 * Domain operation result. Prefer this over [kotlin.Result] at architecture boundaries.
 */
sealed interface Result<out T> {
    data class Success<T>(val value: T) : Result<T>
    data class Error(val error: AppError) : Result<Nothing>
}
