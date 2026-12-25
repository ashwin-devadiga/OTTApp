package com.example.ottapp.feature.home

import com.example.ottapp.core.common.mvi.Action
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.HomePage
import com.example.ottapp.core.domain.model.MediaType

sealed interface HomeAction : Action {
    data object Load : HomeAction
    data object Retry : HomeAction
    data object Refresh : HomeAction
    data object LoadNextPage : HomeAction
    data class PageLoaded(val page: HomePage, val append: Boolean) : HomeAction
    data class LoadFailed(val error: AppError) : HomeAction
    data class TitleClicked(val id: Int, val mediaType: MediaType) : HomeAction
}
