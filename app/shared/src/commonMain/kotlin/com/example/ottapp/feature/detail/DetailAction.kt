package com.example.ottapp.feature.detail

import com.example.ottapp.core.common.mvi.Action
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.TitleDetail

sealed interface DetailAction : Action {
    data object Load : DetailAction
    data object Retry : DetailAction
    data object BackClicked : DetailAction
    data class Loaded(val detail: TitleDetail) : DetailAction
    data class LoadFailed(val error: AppError) : DetailAction
    data class RelatedTitleClicked(val id: Int, val mediaType: MediaType) : DetailAction
}
