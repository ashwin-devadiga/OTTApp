package com.example.ottapp.feature.home

import com.example.ottapp.core.common.mvi.Reducer

class HomeReducer : Reducer<HomeState, HomeAction> {
    override fun reduce(state: HomeState, action: HomeAction): HomeState = when (action) {
        HomeAction.Load,
        HomeAction.Retry,
        HomeAction.Refresh,
        -> state.copy(isLoading = true, isLoadingMore = false, error = null)

        HomeAction.LoadNextPage -> state.copy(isLoadingMore = true, error = null)

        is HomeAction.PageLoaded -> {
            val page = action.page
            if (action.append) {
                state.copy(
                    isLoading = false,
                    isLoadingMore = false,
                    error = null,
                    rails = state.rails + page.rails,
                    page = page.page,
                    totalPages = page.totalPages,
                )
            } else {
                state.copy(
                    isLoading = false,
                    isLoadingMore = false,
                    error = null,
                    hero = page.hero,
                    rails = page.rails,
                    page = page.page,
                    totalPages = page.totalPages,
                )
            }
        }

        is HomeAction.LoadFailed -> state.copy(
            isLoading = false,
            isLoadingMore = false,
            error = action.error,
        )

        is HomeAction.TitleClicked -> state
    }
}
