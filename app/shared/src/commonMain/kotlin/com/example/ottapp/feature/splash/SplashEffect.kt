package com.example.ottapp.feature.splash

import com.example.ottapp.core.common.mvi.Effect

sealed interface SplashEffect : Effect {
    data object NavigateToHome : SplashEffect
    data object NavigateToLogin : SplashEffect
}
