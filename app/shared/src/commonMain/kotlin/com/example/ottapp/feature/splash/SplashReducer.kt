package com.example.ottapp.feature.splash

import com.example.ottapp.core.common.mvi.Reducer

class SplashReducer : Reducer<SplashState, SplashAction> {
    override fun reduce(state: SplashState, action: SplashAction): SplashState = when (action) {
        SplashAction.Started -> state.copy(isLoading = true)
        SplashAction.Completed -> state.copy(isLoading = false)
    }
}
