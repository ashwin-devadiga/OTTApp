package com.example.ottapp.feature.login

sealed interface LoginUiError {
    data object RequiredFields : LoginUiError
    data object PasswordMismatch : LoginUiError
    data object PasswordTooShort : LoginUiError
    data object Network : LoginUiError
    data object Unauthorized : LoginUiError
    data object Generic : LoginUiError
    data class ServerMessage(val message: String) : LoginUiError
}
