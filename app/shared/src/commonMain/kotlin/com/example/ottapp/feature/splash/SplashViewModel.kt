package com.example.ottapp.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SplashViewModel(
    private val reducer: SplashReducer,
) : ViewModel() {

    private val _state = MutableStateFlow(SplashState())
    val state: StateFlow<SplashState> = _state.asStateFlow()

    private val _effects = Channel<SplashEffect>(Channel.BUFFERED)
    val effects: Flow<SplashEffect> = _effects.receiveAsFlow()

    init {
        onAction(SplashAction.Started)
    }

    fun onAction(action: SplashAction) {
        _state.update { reducer.reduce(it, action) }
        when (action) {
            SplashAction.Started -> viewModelScope.launch {
                delay(SPLASH_DELAY_MS)
                onAction(SplashAction.Completed)
                _effects.send(SplashEffect.NavigateToHome)
            }
            SplashAction.Completed -> Unit
        }
    }

    private companion object {
        const val SPLASH_DELAY_MS = 1_500L
    }
}
