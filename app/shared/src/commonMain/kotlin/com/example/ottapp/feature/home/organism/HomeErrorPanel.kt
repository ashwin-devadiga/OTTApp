package com.example.ottapp.feature.home.organism

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.ottapp.core.domain.AppError
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import org.jetbrains.compose.resources.stringResource
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.home_error_generic
import ottapp.app.shared.generated.resources.home_error_network
import ottapp.app.shared.generated.resources.home_retry

@Composable
internal fun HomeErrorPanel(
    error: AppError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when (error) {
        AppError.Network -> stringResource(Res.string.home_error_network)
        is AppError.Unknown -> error.message.ifBlank {
            stringResource(Res.string.home_error_generic)
        }
        AppError.Unauthorized,
        is AppError.Validation,
        -> stringResource(Res.string.home_error_generic)
    }

    Column(
        modifier = modifier.padding(OttDimens.ScreenPaddingHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(OttDimens.ContentGap),
    ) {
        Text(
            text = message,
            color = OttColors.Error,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.heightIn(min = OttDimens.MinTouchTarget),
            colors = ButtonDefaults.buttonColors(
                containerColor = OttColors.Accent,
                contentColor = OttColors.Background,
            ),
        ) {
            Text(text = stringResource(Res.string.home_retry))
        }
    }
}
