package com.example.ottapp.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ottapp.core.domain.Result
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val reducer: LoginReducer,
    private val authHandler: LoginAuthHandler,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects: Flow<LoginEffect> = _effects.receiveAsFlow()

    private var submitJob: Job? = null

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.Submit -> submit()
            LoginAction.ToggleMode,
            is LoginAction.DisplayNameChanged,
            is LoginAction.EmailChanged,
            is LoginAction.PasswordChanged,
            is LoginAction.ConfirmPasswordChanged,
            LoginAction.SubmitStarted,
            LoginAction.AuthSucceeded,
            is LoginAction.AuthFailed,
            -> dispatch(action)
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.isSubmitting) return

        val validationError = validate(current)
        if (validationError != null) {
            dispatch(LoginAction.AuthFailed(validationError))
            return
        }

        dispatch(LoginAction.SubmitStarted)
        submitJob?.cancel()
        submitJob = viewModelScope.launch {
            val result = when (current.mode) {
                LoginMode.SignIn -> authHandler.signIn(
                    email = current.email.trim(),
                    password = current.password,
                )
                LoginMode.Register -> authHandler.register(
                    displayName = current.displayName.trim(),
                    email = current.email.trim(),
                    password = current.password,
                )
            }
            when (result) {
                is Result.Success -> {
                    dispatch(LoginAction.AuthSucceeded)
                    _effects.send(LoginEffect.NavigateToHome)
                }
                is Result.Error -> dispatch(
                    LoginAction.AuthFailed(authHandler.mapError(result.error)),
                )
            }
        }
    }

    private fun validate(state: LoginState): LoginUiError? {
        if (state.email.isBlank() || state.password.isBlank()) {
            return LoginUiError.RequiredFields
        }
        if (state.mode == LoginMode.Register) {
            if (state.displayName.isBlank()) {
                return LoginUiError.RequiredFields
            }
            if (state.password != state.confirmPassword) {
                return LoginUiError.PasswordMismatch
            }
            if (state.password.length < MIN_PASSWORD_LENGTH) {
                return LoginUiError.PasswordTooShort
            }
        }
        return null
    }

    private fun dispatch(action: LoginAction) {
        _state.update { reducer.reduce(it, action) }
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
    }
}
