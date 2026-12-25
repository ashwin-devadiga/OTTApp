package com.example.ottapp.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ottapp.core.domain.model.MediaType
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onOpenTitle: (id: Int, mediaType: MediaType) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.OpenTitle -> onOpenTitle(effect.id, effect.mediaType)
            }
        }
    }

    HomeContent(
        state = state,
        onAction = viewModel::onAction,
    )
}
