package com.example.ottapp.feature.detail

import com.example.ottapp.core.common.mvi.Effect
import com.example.ottapp.core.domain.model.MediaType

sealed interface DetailEffect : Effect {
    data object NavigateBack : DetailEffect
    data class OpenTitle(val id: Int, val mediaType: MediaType) : DetailEffect
}
