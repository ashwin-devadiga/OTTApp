package com.example.ottapp.feature.home

import com.example.ottapp.core.common.mvi.Action
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.HomeCatalog
import com.example.ottapp.core.domain.model.MediaType

sealed interface HomeAction : Action {
    data object Load : HomeAction
    data object Retry : HomeAction
    data object Refresh : HomeAction
    data class CatalogLoaded(val catalog: HomeCatalog) : HomeAction
    data class LoadFailed(val error: AppError) : HomeAction
    data class TitleClicked(val id: Int, val mediaType: MediaType) : HomeAction
}
