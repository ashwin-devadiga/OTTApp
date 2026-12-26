package com.example.ottapp.feature.login

import com.example.ottapp.core.common.mvi.Action

sealed interface LoginAction : Action {
    data object ToggleMode : LoginAction
    data class DisplayNameChanged(val value: String) : LoginAction
    data class EmailChanged(val value: String) : LoginAction
    data class PasswordChanged(val value: String) : LoginAction
    data class ConfirmPasswordChanged(val value: String) : LoginAction
    data object Submit : LoginAction
    data object SubmitStarted : LoginAction
    data object AuthSucceeded : LoginAction
    data class AuthFailed(val error: LoginUiError) : LoginAction
}
