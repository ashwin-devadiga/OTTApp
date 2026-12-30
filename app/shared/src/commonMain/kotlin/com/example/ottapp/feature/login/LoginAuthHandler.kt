package com.example.ottapp.feature.login

import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.LoginUseCase
import com.example.ottapp.core.domain.RegisterUseCase
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.UserSession
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class LoginAuthHandler(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun signIn(email: String, password: String): Result<UserSession> =
        withContext(ioDispatcher) {
            loginUseCase(email = email, password = password)
        }

    suspend fun register(
        displayName: String,
        email: String,
        password: String,
    ): Result<UserSession> =
        withContext(ioDispatcher) {
            registerUseCase(
                displayName = displayName,
                email = email,
                password = password,
            )
        }

    fun mapError(error: AppError): LoginUiError = when (error) {
        AppError.Network -> LoginUiError.Network
        AppError.Unauthorized -> LoginUiError.Unauthorized
        is AppError.Validation ->
            error.message.takeIf { it.isNotBlank() }
                ?.let { LoginUiError.ServerMessage(it) }
                ?: LoginUiError.Generic
        is AppError.Unknown ->
            error.message.takeIf { it.isNotBlank() }
                ?.let { LoginUiError.ServerMessage(it) }
                ?: LoginUiError.Generic
    }
}
