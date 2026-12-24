package com.example.ottapp.feature.home

import com.example.ottapp.core.common.mvi.State
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.Title

data class HomeState(
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val hero: Title? = null,
    val movies: List<Title> = emptyList(),
    val series: List<Title> = emptyList(),
) : State
