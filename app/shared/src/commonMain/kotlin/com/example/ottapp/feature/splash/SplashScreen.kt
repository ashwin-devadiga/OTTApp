package com.example.ottapp.feature.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.splash_brand_name
import ottapp.app.shared.generated.resources.splash_brand_suffix
import ottapp.app.shared.generated.resources.splash_tagline

@Composable
fun SplashScreen(
    onNavigateHome: () -> Unit,
    onNavigateLogin: () -> Unit,
    viewModel: SplashViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SplashEffect.NavigateToHome -> onNavigateHome()
                SplashEffect.NavigateToLogin -> onNavigateLogin()
            }
        }
    }

    SplashContent(state = state)
}

@Composable
internal fun SplashContent(
    state: SplashState,
) {
    val brandAlpha = remember { Animatable(0f) }
    val brandOffsetY = remember { Animatable(18f) }
    val taglineAlpha = remember { Animatable(0f) }
    val progressAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            brandAlpha.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing))
        }
        launch {
            brandOffsetY.animateTo(0f, tween(durationMillis = 700, easing = FastOutSlowInEasing))
        }
        launch {
            taglineAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600, delayMillis = 280, easing = FastOutSlowInEasing),
            )
        }
        launch {
            progressAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, delayMillis = 480, easing = FastOutSlowInEasing),
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SplashPalette.CanvasTop,
                        SplashPalette.CanvasMid,
                        SplashPalette.CanvasBottom,
                    ),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplashPalette.Accent.copy(alpha = 0.14f),
                            SplashPalette.CanvasTop.copy(alpha = 0f),
                        ),
                        center = Offset(0.5f, 0.28f),
                        radius = 900f,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .offset(y = brandOffsetY.value.dp)
                .alpha(brandAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.splash_brand_name),
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 64.sp,
                    letterSpacing = SplashDimens.BrandLetterSpacing.sp,
                    color = SplashPalette.BrandPrimary,
                    shadow = Shadow(
                        color = SplashPalette.CanvasTop.copy(alpha = 0.55f),
                        offset = Offset(0f, 6f),
                        blurRadius = 12f,
                    ),
                ),
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.splash_brand_suffix),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    letterSpacing = SplashDimens.SuffixLetterSpacing.sp,
                    color = SplashPalette.Accent,
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(SplashDimens.BrandToTagline))

            Text(
                text = stringResource(Res.string.splash_tagline),
                modifier = Modifier.alpha(taglineAlpha.value),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    letterSpacing = SplashDimens.TaglineLetterSpacing.sp,
                    color = SplashPalette.BrandMuted,
                ),
                textAlign = TextAlign.Center,
            )
        }

        if (state.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = SplashDimens.BottomInset)
                    .fillMaxWidth(SplashDimens.ProgressWidthFraction)
                    .height(SplashDimens.ProgressHeight)
                    .clip(RoundedCornerShape(SplashDimens.ProgressHeight))
                    .alpha(progressAlpha.value),
                color = SplashPalette.Accent,
                trackColor = SplashPalette.ProgressTrack,
            )
        }
    }
}

@Preview
@Composable
private fun PreviewSplashContent() {
    MaterialTheme {
        SplashContent(state = SplashState(isLoading = true))
    }
}
