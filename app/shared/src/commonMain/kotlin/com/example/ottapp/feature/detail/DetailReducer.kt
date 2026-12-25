package com.example.ottapp.feature.detail

import com.example.ottapp.core.common.mvi.Reducer

class DetailReducer : Reducer<DetailState, DetailAction> {
    override fun reduce(state: DetailState, action: DetailAction): DetailState = when (action) {
        DetailAction.Load,
        DetailAction.Retry,
        -> state.copy(isLoading = true, error = null)

        is DetailAction.Loaded -> state.copy(
            isLoading = false,
            error = null,
            detail = action.detail,
        )

        is DetailAction.LoadFailed -> state.copy(
            isLoading = false,
            error = action.error,
        )

        DetailAction.BackClicked,
        is DetailAction.RelatedTitleClicked,
        -> state
    }
}
