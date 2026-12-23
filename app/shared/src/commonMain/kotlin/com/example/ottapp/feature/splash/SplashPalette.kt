package com.example.ottapp.feature.splash

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Splash-only palette until a shared design-system module exists.
 */
internal object SplashPalette {
    val CanvasTop = Color(0xFF07080A)
    val CanvasMid = Color(0xFF12161C)
    val CanvasBottom = Color(0xFF1A1410)
    val Accent = Color(0xFFD4A05A)
    val BrandPrimary = Color(0xFFF4F0E8)
    val BrandMuted = Color(0xFFB8B2A6)
    val ProgressTrack = Color(0x33F4F0E8)
}

internal object SplashDimens {
    val BrandLetterSpacing = 8f
    val SuffixLetterSpacing = 6f
    val TaglineLetterSpacing = 1.2f
    val ProgressWidthFraction = 0.28f
    val ProgressHeight = 2.dp
    val BrandToTagline = 20.dp
    val BottomInset = 56.dp
}
