package com.example.ottapp.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val reducer: ProfileReducer,
    private val handler: ProfileHandler,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _effects = Channel<ProfileEffect>(Channel.BUFFERED)
    val effects: Flow<ProfileEffect> = _effects.receiveAsFlow()

    init {
        onAction(ProfileAction.Load)
    }

    fun onAction(action: ProfileAction) {
        when (action) {
            ProfileAction.Load -> dispatch(handler.loadSession())
            is ProfileAction.SessionLoaded -> dispatch(action)
            ProfileAction.LoginClicked -> viewModelScope.launch {
                _effects.send(ProfileEffect.NavigateToLogin)
            }
            ProfileAction.LogoutClicked -> viewModelScope.launch {
                handler.logout()
                dispatch(
                    ProfileAction.SessionLoaded(
                        isLoggedIn = false,
                        displayName = "",
                        email = "",
                    ),
                )
                _effects.send(ProfileEffect.NavigateToLogin)
            }
        }
    }

    private fun dispatch(action: ProfileAction) {
        _state.update { reducer.reduce(it, action) }
    }
}
