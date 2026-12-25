package com.example.ottapp.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ottapp.core.domain.Result
import com.example.ottapp.core.domain.model.MediaType
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    private val mediaType: MediaType,
    private val titleId: Int,
    private val reducer: DetailReducer,
    private val detailHandler: DetailHandler,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    private val _effects = Channel<DetailEffect>(Channel.BUFFERED)
    val effects: Flow<DetailEffect> = _effects.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        onAction(DetailAction.Load)
    }

    fun onAction(action: DetailAction) {
        when (action) {
            DetailAction.Load,
            DetailAction.Retry,
            -> load(action)

            DetailAction.BackClicked -> {
                _effects.trySend(DetailEffect.NavigateBack)
            }

            is DetailAction.RelatedTitleClicked -> {
                _effects.trySend(
                    DetailEffect.OpenTitle(
                        id = action.id,
                        mediaType = action.mediaType,
                    ),
                )
            }

            is DetailAction.Loaded,
            is DetailAction.LoadFailed,
            -> dispatch(action)
        }
    }

    private fun load(reduceAction: DetailAction) {
        dispatch(reduceAction)
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val result = detailHandler.load(mediaType, titleId)) {
                is Result.Success -> dispatch(DetailAction.Loaded(result.value))
                is Result.Error -> dispatch(DetailAction.LoadFailed(result.error))
            }
        }
    }

    private fun dispatch(action: DetailAction) {
        _state.update { reducer.reduce(it, action) }
    }
}
