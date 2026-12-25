package com.example.ottapp.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ottapp.core.domain.Result
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val reducer: HomeReducer,
    private val catalogHandler: HomeCatalogHandler,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = _effects.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        onAction(HomeAction.Load)
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.Load,
            HomeAction.Retry,
            HomeAction.Refresh,
            -> loadPage(page = 1, append = false, reduceAction = action)

            HomeAction.LoadNextPage -> {
                val current = _state.value
                if (!current.canLoadMore) return
                loadPage(
                    page = current.page + 1,
                    append = true,
                    reduceAction = action,
                )
            }

            is HomeAction.TitleClicked -> viewModelScope.launch {
                _effects.send(
                    HomeEffect.OpenTitle(
                        id = action.id,
                        mediaType = action.mediaType,
                    ),
                )
            }

            is HomeAction.PageLoaded,
            is HomeAction.LoadFailed,
            -> dispatch(action)
        }
    }

    private fun loadPage(page: Int, append: Boolean, reduceAction: HomeAction) {
        dispatch(reduceAction)
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val result = catalogHandler.load(page)) {
                is Result.Success -> dispatch(
                    HomeAction.PageLoaded(
                        page = result.value,
                        append = append,
                    ),
                )
                is Result.Error -> dispatch(HomeAction.LoadFailed(result.error))
            }
        }
    }

    private fun dispatch(action: HomeAction) {
        _state.update { reducer.reduce(it, action) }
    }
}
