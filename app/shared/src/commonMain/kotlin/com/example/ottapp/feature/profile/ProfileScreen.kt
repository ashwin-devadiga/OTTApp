package com.example.ottapp.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.profile_email_label
import ottapp.app.shared.generated.resources.profile_logged_out_body
import ottapp.app.shared.generated.resources.profile_login_cta
import ottapp.app.shared.generated.resources.profile_logout_cta
import ottapp.app.shared.generated.resources.profile_name_label
import ottapp.app.shared.generated.resources.profile_title

@Composable
fun ProfileScreen(
    onNavigateLogin: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProfileEffect.NavigateToLogin -> onNavigateLogin()
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAction(ProfileAction.Load)
    }

    ProfileContent(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
internal fun ProfileContent(
    state: ProfileState,
    onAction: (ProfileAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OttColors.Background)
            .padding(
                horizontal = OttDimens.ScreenPaddingHorizontal,
                vertical = OttDimens.SectionSpacing,
            ),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = stringResource(Res.string.profile_title),
            color = OttColors.OnBackground,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))

        if (state.isLoggedIn) {
            Text(
                text = stringResource(Res.string.profile_name_label),
                color = OttColors.OnSurfaceMuted,
                fontSize = 13.sp,
            )
            Text(
                text = state.displayName,
                color = OttColors.OnBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = OttDimens.ItemSpacing / 2),
            )

            Spacer(modifier = Modifier.height(OttDimens.ContentGap))

            Text(
                text = stringResource(Res.string.profile_email_label),
                color = OttColors.OnSurfaceMuted,
                fontSize = 13.sp,
            )
            Text(
                text = state.email,
                color = OttColors.OnBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = OttDimens.ItemSpacing / 2),
            )

            Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))

            OutlinedButton(
                onClick = { onAction(ProfileAction.LogoutClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = OttDimens.MinTouchTarget),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = OttColors.Accent,
                ),
            ) {
                Text(text = stringResource(Res.string.profile_logout_cta))
            }
        } else {
            Text(
                text = stringResource(Res.string.profile_logged_out_body),
                color = OttColors.OnSurfaceMuted,
                fontSize = 15.sp,
                textAlign = TextAlign.Start,
            )

            Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))

            Button(
                onClick = { onAction(ProfileAction.LoginClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = OttDimens.MinTouchTarget),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OttColors.Accent,
                    contentColor = OttColors.Background,
                ),
            ) {
                Text(text = stringResource(Res.string.profile_login_cta))
            }
        }
    }
}

@Preview
@Composable
private fun PreviewProfileLoggedIn() {
    MaterialTheme {
        ProfileContent(
            state = ProfileState(
                isLoggedIn = true,
                displayName = "Ashwin",
                email = "ashwin@example.com",
            ),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun PreviewProfileLoggedOut() {
    MaterialTheme {
        ProfileContent(
            state = ProfileState(isLoggedIn = false),
            onAction = {},
        )
    }
}
