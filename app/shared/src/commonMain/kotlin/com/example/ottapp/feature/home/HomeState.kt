package com.example.ottapp.feature.home

import com.example.ottapp.core.common.mvi.State
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.Rail
import com.example.ottapp.core.domain.model.Title

data class HomeState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: AppError? = null,
    val hero: Title? = null,
    val rails: List<Rail> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
) : State {
    val canLoadMore: Boolean
        get() = page > 0 && page < totalPages && !isLoading && !isLoadingMore
}
