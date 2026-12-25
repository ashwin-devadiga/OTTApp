package com.example.ottapp.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.Title
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import com.example.ottapp.feature.home.organism.HomeErrorPanel
import com.example.ottapp.feature.home.organism.HomeHero
import com.example.ottapp.feature.home.organism.HomeRail
import org.jetbrains.compose.resources.stringResource
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.home_rail_movies
import ottapp.app.shared.generated.resources.home_rail_series
import ottapp.app.shared.generated.resources.home_tmdb_attribution

@Composable
internal fun HomeContent(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
) {
    val hasCatalog =
        state.hero != null || state.movies.isNotEmpty() || state.series.isNotEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OttColors.Background),
    ) {
        when {
            state.isLoading && !hasCatalog -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = OttColors.Accent,
                )
            }

            state.error != null && !hasCatalog -> {
                HomeErrorPanel(
                    error = state.error,
                    onRetry = { onAction(HomeAction.Retry) },
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            else -> {
                PullToRefreshBox(
                    isRefreshing = state.isLoading && hasCatalog,
                    onRefresh = { onAction(HomeAction.Refresh) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    HomeCatalogOrganism(
                        state = state,
                        onAction = onAction,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCatalogOrganism(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        state.hero?.let { hero ->
            HomeHero(
                title = hero,
                onClick = {
                    onAction(HomeAction.TitleClicked(hero.id, hero.mediaType))
                },
            )
        }

        Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))

        if (state.movies.isNotEmpty()) {
            HomeRail(
                title = stringResource(Res.string.home_rail_movies),
                titles = state.movies,
                onTitleClick = { title ->
                    onAction(HomeAction.TitleClicked(title.id, title.mediaType))
                },
            )
            Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))
        }

        if (state.series.isNotEmpty()) {
            HomeRail(
                title = stringResource(Res.string.home_rail_series),
                titles = state.series,
                onTitleClick = { title ->
                    onAction(HomeAction.TitleClicked(title.id, title.mediaType))
                },
            )
        }

        Text(
            text = stringResource(Res.string.home_tmdb_attribution),
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = OttDimens.ScreenPaddingHorizontal,
                    end = OttDimens.ScreenPaddingHorizontal,
                    top = OttDimens.FooterTop,
                    bottom = OttDimens.FooterBottom,
                ),
            color = OttColors.OnSurfaceMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview
@Composable
private fun PreviewHomeContentLoading() {
    MaterialTheme {
        HomeContent(
            state = HomeState(isLoading = true),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun PreviewHomeContentError() {
    MaterialTheme {
        HomeContent(
            state = HomeState(error = AppError.Network),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun PreviewHomeContentSuccess() {
    MaterialTheme {
        HomeContent(
            state = sampleSuccessState(),
            onAction = {},
        )
    }
}

@Preview(fontScale = 1.5f, name = "Home success large font")
@Composable
private fun PreviewHomeContentSuccessLargeFont() {
    MaterialTheme {
        HomeContent(
            state = sampleSuccessState(),
            onAction = {},
        )
    }
}

private fun sampleSuccessState() = HomeState(
    hero = sampleTitle(1, "Night Drive", MediaType.MOVIE),
    movies = listOf(
        sampleTitle(2, "Coastline", MediaType.MOVIE),
        sampleTitle(3, "Red Signal", MediaType.MOVIE),
    ),
    series = listOf(
        sampleTitle(4, "Harbor", MediaType.SERIES),
    ),
)

private fun sampleTitle(id: Int, name: String, type: MediaType) = Title(
    id = id,
    mediaType = type,
    name = name,
    overview = "",
    posterUrl = null,
    backdropUrl = null,
)
