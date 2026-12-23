package com.example.ottapp.feature.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay

private const val SPLASH_DELAY_MS = 1_500L

@Composable
fun SplashScreen(
    onNavigateHome: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(SPLASH_DELAY_MS)
        onNavigateHome()
    }
    SplashContent()
}

@Composable
fun SplashContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "OTTApp")
    }
}
