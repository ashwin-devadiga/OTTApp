package com.example.ottapp.feature.home.organism

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.ottapp.core.domain.model.Title
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import org.jetbrains.compose.resources.stringResource
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.home_poster_cd

@Composable
internal fun HomeHero(
    title: Title,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val placeholder = ColorPainter(OttColors.MediaPlaceholder)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(OttDimens.HeroHeight)
            .background(OttColors.MediaPlaceholder)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        AsyncImage(
            model = title.backdropUrl ?: title.posterUrl,
            contentDescription = stringResource(Res.string.home_poster_cd, title.name),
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
                            OttColors.Background.copy(alpha = 0.15f),
                            OttColors.Scrim,
                        ),
                    ),
                ),
        )
        Text(
            text = title.name,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(OttDimens.ScreenPaddingHorizontal)
                .padding(bottom = OttDimens.ContentGap),
            color = OttColors.OnBackground,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
