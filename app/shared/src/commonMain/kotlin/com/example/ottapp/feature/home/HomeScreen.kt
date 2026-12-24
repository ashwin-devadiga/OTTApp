package com.example.ottapp.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                // Detail screen is out of Phase 5 scope — Effect only.
                is HomeEffect.OpenTitle -> Unit
            }
        }
    }

    HomeContent(
        state = state,
        onAction = viewModel::onAction,
    )
}
