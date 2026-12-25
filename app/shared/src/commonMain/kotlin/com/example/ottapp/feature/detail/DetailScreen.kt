package com.example.ottapp.feature.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ottapp.core.domain.model.MediaType
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DetailScreen(
    mediaType: MediaType,
    titleId: Int,
    onBack: () -> Unit,
    onOpenTitle: (id: Int, mediaType: MediaType) -> Unit,
    viewModel: DetailViewModel = koinViewModel(
        key = "${mediaType.name}-$titleId",
        parameters = { parametersOf(mediaType, titleId) },
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel, onOpenTitle) {
        viewModel.effects.collect { effect ->
            when (effect) {
                DetailEffect.NavigateBack -> onBack()
                is DetailEffect.OpenTitle -> onOpenTitle(effect.id, effect.mediaType)
            }
        }
    }

    DetailContent(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
    )
}
