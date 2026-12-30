package com.example.ottapp.feature.login

import com.example.ottapp.core.common.mvi.Reducer

class LoginReducer : Reducer<LoginState, LoginAction> {
    override fun reduce(state: LoginState, action: LoginAction): LoginState = when (action) {
        LoginAction.ToggleMode -> state.copy(
            mode = when (state.mode) {
                LoginMode.SignIn -> LoginMode.Register
                LoginMode.Register -> LoginMode.SignIn
            },
            error = null,
            isSubmitting = false,
            confirmPassword = "",
            displayName = if (state.mode == LoginMode.Register) "" else state.displayName,
        )

        is LoginAction.DisplayNameChanged -> state.copy(
            displayName = action.value,
            error = null,
        )

        is LoginAction.EmailChanged -> state.copy(
            email = action.value,
            error = null,
        )

        is LoginAction.PasswordChanged -> state.copy(
            password = action.value,
            error = null,
        )

        is LoginAction.ConfirmPasswordChanged -> state.copy(
            confirmPassword = action.value,
            error = null,
        )

        LoginAction.Submit -> state

        LoginAction.SubmitStarted -> state.copy(
            isSubmitting = true,
            error = null,
        )

        LoginAction.AuthSucceeded -> state.copy(
            isSubmitting = false,
            error = null,
            password = "",
            confirmPassword = "",
        )

        is LoginAction.AuthFailed -> state.copy(
            isSubmitting = false,
            error = action.error,
        )
    }
}
