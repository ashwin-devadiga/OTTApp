package com.example.ottapp.feature.detail

import com.example.ottapp.core.common.mvi.Effect

sealed interface DetailEffect : Effect {
    data object NavigateBack : DetailEffect
}
