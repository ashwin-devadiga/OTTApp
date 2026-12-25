package com.example.ottapp.designsystem.molecule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens

/**
 * Shared poster molecule — no ViewModel / feature types.
 */
@Composable
fun PosterCard(
    imageUrl: String?,
    title: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val placeholder = ColorPainter(OttColors.MediaPlaceholder)
    Column(
        modifier = modifier
            .width(OttDimens.PosterWidth)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .width(OttDimens.PosterWidth)
                .height(OttDimens.PosterHeight)
                .clip(RoundedCornerShape(OttDimens.PosterCorner))
                .background(OttColors.MediaPlaceholder),
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = placeholder,
                error = placeholder,
                fallback = placeholder,
            )
        }
        Spacer(modifier = Modifier.height(OttDimens.ItemSpacing))
        Text(
            text = title,
            color = OttColors.OnBackground,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
