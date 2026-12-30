package com.example.ottapp.feature.login

import com.example.ottapp.core.common.mvi.Effect

sealed interface LoginEffect : Effect {
    data object NavigateToHome : LoginEffect
}
