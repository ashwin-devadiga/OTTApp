package com.example.ottapp.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.ottapp.app.image.InstallCoilImageLoader
import com.example.ottapp.app.navigation.OttNavHost
import com.example.ottapp.designsystem.token.OttColors

private val OttDarkColorScheme = darkColorScheme(
    primary = OttColors.Accent,
    onPrimary = OttColors.Background,
    background = OttColors.Background,
    onBackground = OttColors.OnBackground,
    surface = OttColors.Surface,
    onSurface = OttColors.OnBackground,
    error = OttColors.Error,
)

@Composable
@Preview
fun App() {
    InstallCoilImageLoader()
    MaterialTheme(colorScheme = OttDarkColorScheme) {
        OttNavHost()
    }
}
