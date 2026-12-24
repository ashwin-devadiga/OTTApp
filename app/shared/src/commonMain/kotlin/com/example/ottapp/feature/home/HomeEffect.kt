package com.example.ottapp.feature.home

import com.example.ottapp.core.common.mvi.Effect
import com.example.ottapp.core.domain.model.MediaType

sealed interface HomeEffect : Effect {
    data class OpenTitle(val id: Int, val mediaType: MediaType) : HomeEffect
}
