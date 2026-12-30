package com.example.ottapp.feature.login

import com.example.ottapp.core.common.mvi.State

data class LoginState(
    val mode: LoginMode = LoginMode.SignIn,
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isSubmitting: Boolean = false,
    val error: LoginUiError? = null,
) : State
