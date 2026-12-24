package com.example.ottapp.feature.home.organism

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ottapp.core.domain.model.Title
import com.example.ottapp.designsystem.molecule.HorizontalScrollRow
import com.example.ottapp.designsystem.molecule.PosterCard
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import org.jetbrains.compose.resources.stringResource
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.home_poster_cd

@Composable
internal fun HomeRail(
    title: String,
    titles: List<Title>,
    onTitleClick: (Title) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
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
                    contentDescription = stringResource(Res.string.home_poster_cd, item.name),
                    onClick = { onTitleClick(item) },
                )
            }
        }
    }
}
