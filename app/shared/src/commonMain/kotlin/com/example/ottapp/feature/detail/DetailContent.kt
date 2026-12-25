package com.example.ottapp.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.core.domain.model.Title
import com.example.ottapp.core.domain.model.TitleDetail
import com.example.ottapp.designsystem.icon.OttIcons
import com.example.ottapp.designsystem.molecule.HorizontalScrollRow
import com.example.ottapp.designsystem.molecule.PosterCard
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import org.jetbrains.compose.resources.stringResource
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.detail_back_cd
import ottapp.app.shared.generated.resources.detail_backdrop_cd
import ottapp.app.shared.generated.resources.detail_episodes
import ottapp.app.shared.generated.resources.detail_error_generic
import ottapp.app.shared.generated.resources.detail_error_network
import ottapp.app.shared.generated.resources.detail_media_movie
import ottapp.app.shared.generated.resources.detail_media_series
import ottapp.app.shared.generated.resources.detail_overview_label
import ottapp.app.shared.generated.resources.detail_poster_cd
import ottapp.app.shared.generated.resources.detail_rating
import ottapp.app.shared.generated.resources.detail_related_title
import ottapp.app.shared.generated.resources.detail_retry
import ottapp.app.shared.generated.resources.detail_runtime_minutes
import ottapp.app.shared.generated.resources.detail_seasons
import kotlin.math.round

@Composable
internal fun DetailContent(
    state: DetailState,
    onAction: (DetailAction) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OttColors.Background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(OttDimens.MinTouchTarget)
                .background(Color.Transparent)
                .padding(start = OttDimens.ScreenPaddingHorizontal / 2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DetailBackButton(onBack = onBack)
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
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
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                state.detail != null -> {
                    DetailBody(
                        detail = state.detail,
                        onRelatedClick = { title ->
                            onAction(
                                DetailAction.RelatedTitleClicked(
                                    id = title.id,
                                    mediaType = title.mediaType,
                                ),
                            )
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailBody(
    detail: TitleDetail,
    onRelatedClick: (Title) -> Unit,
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
                .height(OttDimens.DetailHeroHeight)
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
                                OttColors.Background.copy(alpha = 0.35f),
                                OttColors.Background.copy(alpha = 0.15f),
                                OttColors.Scrim,
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = OttDimens.ScreenPaddingHorizontal)
                    .padding(bottom = OttDimens.SectionSpacing),
            ) {
                Text(
                    text = mediaTypeLabel(detail.mediaType),
                    color = OttColors.Accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(OttDimens.ItemSpacing))
                Text(
                    text = detail.name,
                    color = OttColors.OnBackground,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                val metaLine = buildMetaLine(detail)
                if (metaLine.isNotBlank()) {
                    Spacer(modifier = Modifier.height(OttDimens.ItemSpacing))
                    Text(
                        text = metaLine,
                        color = OttColors.OnSurfaceMuted,
                        fontSize = 14.sp,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = OttDimens.ScreenPaddingHorizontal)
                .offset(y = (-OttDimens.PosterHeight / 4))
                .padding(bottom = OttDimens.ContentGap),
            horizontalArrangement = Arrangement.spacedBy(OttDimens.ContentGap),
            verticalAlignment = Alignment.Bottom,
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = OttDimens.ItemSpacing),
                verticalArrangement = Arrangement.spacedBy(OttDimens.ItemSpacing),
            ) {
                if (detail.tagline.isNotBlank()) {
                    Text(
                        text = detail.tagline,
                        color = OttColors.OnSurfaceMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                if (detail.status.isNotBlank()) {
                    Text(
                        text = detail.status,
                        color = OttColors.Accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                seriesStats(detail)?.let { stats ->
                    Text(
                        text = stats,
                        color = OttColors.OnSurfaceMuted,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        if (detail.genres.isNotEmpty()) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = OttDimens.ScreenPaddingHorizontal),
                horizontalArrangement = Arrangement.spacedBy(OttDimens.ItemSpacing),
                verticalArrangement = Arrangement.spacedBy(OttDimens.ItemSpacing),
            ) {
                detail.genres.forEach { genre ->
                    GenreChip(label = genre)
                }
            }
            Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))
        }

        if (detail.overview.isNotBlank()) {
            Text(
                text = stringResource(Res.string.detail_overview_label),
                modifier = Modifier.padding(horizontal = OttDimens.ScreenPaddingHorizontal),
                color = OttColors.OnBackground,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(OttDimens.ItemSpacing))
            Text(
                text = detail.overview,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = OttDimens.ScreenPaddingHorizontal),
                color = OttColors.OnSurfaceMuted,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
            Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))
        }

        if (detail.related.isNotEmpty()) {
            RelatedRail(
                titles = detail.related,
                onTitleClick = onRelatedClick,
            )
        }

        Spacer(modifier = Modifier.height(OttDimens.FooterBottom))
    }
}

@Composable
private fun RelatedRail(
    titles: List<Title>,
    onTitleClick: (Title) -> Unit,
) {
    Column {
        Text(
            text = stringResource(Res.string.detail_related_title),
            modifier = Modifier.padding(horizontal = OttDimens.ScreenPaddingHorizontal),
            color = OttColors.OnBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(OttDimens.ContentGap))
        HorizontalScrollRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = OttDimens.ScreenPaddingHorizontal),
            horizontalArrangement = Arrangement.spacedBy(OttDimens.ItemSpacing),
        ) {
            titles.forEach { item ->
                PosterCard(
                    imageUrl = item.posterUrl,
                    title = item.name,
                    contentDescription = stringResource(Res.string.detail_poster_cd, item.name),
                    onClick = { onTitleClick(item) },
                )
            }
        }
    }
}

@Composable
private fun DetailBackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val contentDescription = stringResource(Res.string.detail_back_cd)
    Box(
        modifier = modifier
            .size(OttDimens.MinTouchTarget)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onBack,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = OttIcons.ArrowBack,
            contentDescription = contentDescription,
            tint = OttColors.OnBackground,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun GenreChip(label: String) {
    Text(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(OttDimens.MetaChipCorner))
            .background(OttColors.Surface)
            .padding(
                horizontal = OttDimens.ContentGap,
                vertical = OttDimens.ItemSpacing / 2,
            ),
        color = OttColors.OnBackground,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun buildMetaLine(detail: TitleDetail): String {
    val parts = buildList {
        if (detail.releaseYear.isNotBlank()) add(detail.releaseYear)
        detail.runtimeMinutes?.takeIf { it > 0 }?.let {
            add(stringResource(Res.string.detail_runtime_minutes, it))
        }
        if (detail.voteAverage > 0.0) {
            val rounded = (round(detail.voteAverage * 10.0) / 10.0).toString()
            add(stringResource(Res.string.detail_rating, rounded))
        }
    }
    return parts.joinToString(separator = " · ")
}

@Composable
private fun seriesStats(detail: TitleDetail): String? {
    if (detail.mediaType != MediaType.SERIES) return null
    val parts = buildList {
        detail.numberOfSeasons?.takeIf { it > 0 }?.let {
            add(stringResource(Res.string.detail_seasons, it))
        }
        detail.numberOfEpisodes?.takeIf { it > 0 }?.let {
            add(stringResource(Res.string.detail_episodes, it))
        }
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(separator = " · ")
}

@Composable
private fun DetailErrorPanel(
    error: AppError,
    onRetry: () -> Unit,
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
            onBack = {},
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
            onBack = {},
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
                    related = listOf(
                        Title(
                            id = 10,
                            mediaType = MediaType.MOVIE,
                            name = "Coastline",
                            overview = "",
                            posterUrl = null,
                            backdropUrl = null,
                        ),
                    ),
                ),
            ),
            onAction = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewDetailSeries() {
    MaterialTheme {
        DetailContent(
            state = DetailState(
                detail = TitleDetail(
                    id = 2,
                    mediaType = MediaType.SERIES,
                    name = "Harbor",
                    overview = "A coastal town hides more than fog.",
                    tagline = "Tide never forgets.",
                    releaseYear = "2023",
                    runtimeMinutes = 48,
                    voteAverage = 8.1,
                    genres = listOf("Drama", "Mystery"),
                    status = "Returning Series",
                    numberOfSeasons = 3,
                    numberOfEpisodes = 24,
                    posterUrl = null,
                    backdropUrl = null,
                    related = emptyList(),
                ),
            ),
            onAction = {},
            onBack = {},
        )
    }
}
