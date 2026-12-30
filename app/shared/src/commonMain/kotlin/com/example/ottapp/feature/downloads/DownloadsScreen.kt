package com.example.ottapp.feature.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import org.jetbrains.compose.resources.stringResource
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.downloads_empty
import ottapp.app.shared.generated.resources.downloads_title

@Composable
fun DownloadsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OttColors.Background)
            .padding(OttDimens.ScreenPaddingHorizontal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.downloads_title),
            color = OttColors.OnBackground,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(Res.string.downloads_empty),
            modifier = Modifier.padding(top = OttDimens.ContentGap),
            color = OttColors.OnSurfaceMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}
