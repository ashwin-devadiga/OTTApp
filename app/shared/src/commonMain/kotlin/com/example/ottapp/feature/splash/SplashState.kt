package com.example.ottapp.feature.splash

import com.example.ottapp.core.common.mvi.State

data class SplashState(
    val isLoading: Boolean = true,
) : State
