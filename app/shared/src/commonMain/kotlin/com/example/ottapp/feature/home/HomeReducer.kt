package com.example.ottapp.feature.home

import com.example.ottapp.core.common.mvi.Reducer

class HomeReducer : Reducer<HomeState, HomeAction> {
    override fun reduce(state: HomeState, action: HomeAction): HomeState = when (action) {
        HomeAction.Load,
        HomeAction.Retry,
        HomeAction.Refresh,
        -> state.copy(isLoading = true, error = null)

        is HomeAction.CatalogLoaded -> state.copy(
            isLoading = false,
            error = null,
            hero = action.catalog.hero,
            movies = action.catalog.movies,
            series = action.catalog.series,
        )

        is HomeAction.LoadFailed -> state.copy(
            isLoading = false,
            error = action.error,
        )

        is HomeAction.TitleClicked -> state
    }
}
