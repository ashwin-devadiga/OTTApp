package com.example.ottapp.feature.splash

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ottapp.designsystem.token.OttColors

/**
 * Splash organism accents. Shared atoms come from [OttColors].
 */
internal object SplashPalette {
    val CanvasTop = Color(0xFF07080A)
    val CanvasMid = Color(0xFF12161C)
    val CanvasBottom = Color(0xFF1A1410)
    val Accent = OttColors.Accent
    val BrandPrimary = OttColors.OnBackground
    val BrandMuted = OttColors.OnSurfaceMuted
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
