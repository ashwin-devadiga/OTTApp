package com.example.ottapp.feature.profile

import com.example.ottapp.core.common.mvi.Effect

sealed interface ProfileEffect : Effect {
    data object NavigateToLogin : ProfileEffect
}
