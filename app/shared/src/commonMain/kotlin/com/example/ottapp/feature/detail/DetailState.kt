package com.example.ottapp.feature.detail

import com.example.ottapp.core.common.mvi.State
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.TitleDetail

data class DetailState(
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val detail: TitleDetail? = null,
) : State
