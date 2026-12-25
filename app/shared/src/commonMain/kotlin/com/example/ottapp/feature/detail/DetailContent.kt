package com.example.ottapp.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.TitleDetail
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import org.jetbrains.compose.resources.stringResource
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.detail_back
import ottapp.app.shared.generated.resources.detail_backdrop_cd
import ottapp.app.shared.generated.resources.detail_error_generic
import ottapp.app.shared.generated.resources.detail_error_network
import ottapp.app.shared.generated.resources.detail_media_movie
import ottapp.app.shared.generated.resources.detail_media_series
import ottapp.app.shared.generated.resources.detail_poster_cd
import ottapp.app.shared.generated.resources.detail_retry

@Composable
internal fun DetailContent(
    state: DetailState,
    onAction: (DetailAction) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OttColors.Background),
    ) {
        when {
            state.isLoading && state.detail == null -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = OttColors.Accent,
                )
            }

            state.error != null && state.detail == null -> {
                DetailErrorPanel(
                    error = state.error,
                    onRetry = { onAction(DetailAction.Retry) },
                    onBack = { onAction(DetailAction.BackClicked) },
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            state.detail != null -> {
                DetailBody(
                    detail = state.detail,
                    onBack = { onAction(DetailAction.BackClicked) },
                )
            }
        }
    }
}

@Composable
private fun DetailBody(
    detail: TitleDetail,
    onBack: () -> Unit,
) {
    val placeholder = ColorPainter(OttColors.MediaPlaceholder)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(OttDimens.HeroHeight)
                .background(OttColors.MediaPlaceholder),
        ) {
            AsyncImage(
                model = detail.backdropUrl ?: detail.posterUrl,
                contentDescription = stringResource(Res.string.detail_backdrop_cd, detail.name),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = placeholder,
                error = placeholder,
                fallback = placeholder,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                OttColors.Background.copy(alpha = 0.2f),
                                OttColors.Scrim,
                            ),
                        ),
                    ),
            )
            TextButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(OttDimens.ContentGap)
                    .heightIn(min = OttDimens.MinTouchTarget),
            ) {
                Text(
                    text = stringResource(Res.string.detail_back),
                    color = OttColors.OnBackground,
                    fontSize = 16.sp,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = OttDimens.ScreenPaddingHorizontal)
                .padding(top = OttDimens.ContentGap),
            horizontalArrangement = Arrangement.spacedBy(OttDimens.ContentGap),
        ) {
            Box(
                modifier = Modifier
                    .width(OttDimens.PosterWidth)
                    .height(OttDimens.PosterHeight)
                    .clip(RoundedCornerShape(OttDimens.PosterCorner))
                    .background(OttColors.MediaPlaceholder),
            ) {
                AsyncImage(
                    model = detail.posterUrl,
                    contentDescription = stringResource(Res.string.detail_poster_cd, detail.name),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    placeholder = placeholder,
                    error = placeholder,
                    fallback = placeholder,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = detail.name,
                    color = OttColors.OnBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(OttDimens.ItemSpacing))
                Text(
                    text = mediaTypeLabel(detail.mediaType),
                    color = OttColors.Accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (detail.tagline.isNotBlank()) {
                    Spacer(modifier = Modifier.height(OttDimens.ItemSpacing))
                    Text(
                        text = detail.tagline,
                        color = OttColors.OnSurfaceMuted,
                        fontSize = 14.sp,
                    )
                }
            }
        }

        if (detail.overview.isNotBlank()) {
            Text(
                text = detail.overview,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = OttDimens.ScreenPaddingHorizontal,
                        vertical = OttDimens.SectionSpacing,
                    ),
                color = OttColors.OnBackground,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
        } else {
            Spacer(modifier = Modifier.height(OttDimens.FooterBottom))
        }
    }
}

@Composable
private fun DetailErrorPanel(
    error: AppError,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when (error) {
        AppError.Network -> stringResource(Res.string.detail_error_network)
        is AppError.Unknown -> error.message.ifBlank {
            stringResource(Res.string.detail_error_generic)
        }
        AppError.Unauthorized,
        is AppError.Validation,
        -> stringResource(Res.string.detail_error_generic)
    }

    Column(
        modifier = modifier.padding(OttDimens.ScreenPaddingHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(OttDimens.ContentGap),
    ) {
        Text(
            text = message,
            color = OttColors.Error,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.heightIn(min = OttDimens.MinTouchTarget),
            colors = ButtonDefaults.buttonColors(
                containerColor = OttColors.Accent,
                contentColor = OttColors.Background,
            ),
        ) {
            Text(text = stringResource(Res.string.detail_retry))
        }
        TextButton(
            onClick = onBack,
            modifier = Modifier.heightIn(min = OttDimens.MinTouchTarget),
        ) {
            Text(
                text = stringResource(Res.string.detail_back),
                color = OttColors.OnBackground,
            )
        }
    }
}

@Composable
private fun mediaTypeLabel(mediaType: MediaType): String = when (mediaType) {
    MediaType.MOVIE -> stringResource(Res.string.detail_media_movie)
    MediaType.SERIES -> stringResource(Res.string.detail_media_series)
}

@Preview
@Composable
private fun PreviewDetailLoading() {
    MaterialTheme {
        DetailContent(
            state = DetailState(isLoading = true),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun PreviewDetailError() {
    MaterialTheme {
        DetailContent(
            state = DetailState(error = AppError.Network),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun PreviewDetailSuccess() {
    MaterialTheme {
        DetailContent(
            state = DetailState(
                detail = TitleDetail(
                    id = 1,
                    mediaType = MediaType.MOVIE,
                    name = "Night Drive",
                    overview = "A courier races through the city after dark.",
                    tagline = "Keep the headlights on.",
                    releaseYear = "2024",
                    runtimeMinutes = 118,
                    voteAverage = 7.4,
                    genres = listOf("Thriller", "Crime"),
                    status = "Released",
                    numberOfSeasons = null,
                    numberOfEpisodes = null,
                    posterUrl = null,
                    backdropUrl = null,
                ),
            ),
            onAction = {},
        )
    }
}
