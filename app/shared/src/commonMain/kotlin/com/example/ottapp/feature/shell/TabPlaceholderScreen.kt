package com.example.ottapp.feature.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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

@Composable
fun TabPlaceholderScreen(
    title: String,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OttColors.Background)
            .padding(OttDimens.ScreenPaddingHorizontal),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            color = OttColors.OnBackground,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
}
