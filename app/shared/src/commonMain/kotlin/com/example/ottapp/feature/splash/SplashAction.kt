package com.example.ottapp.feature.splash

import com.example.ottapp.core.common.mvi.Action

sealed interface SplashAction : Action {
    data object Started : SplashAction
    data object Completed : SplashAction
}
