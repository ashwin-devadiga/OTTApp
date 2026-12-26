package com.example.ottapp.feature.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ottapp.designsystem.token.OttColors
import com.example.ottapp.designsystem.token.OttDimens
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.login_confirm_password_label
import ottapp.app.shared.generated.resources.login_display_name_label
import ottapp.app.shared.generated.resources.login_email_label
import ottapp.app.shared.generated.resources.login_error_generic
import ottapp.app.shared.generated.resources.login_error_network
import ottapp.app.shared.generated.resources.login_error_password_mismatch
import ottapp.app.shared.generated.resources.login_error_password_too_short
import ottapp.app.shared.generated.resources.login_error_required
import ottapp.app.shared.generated.resources.login_error_unauthorized
import ottapp.app.shared.generated.resources.login_password_label
import ottapp.app.shared.generated.resources.login_register_cta
import ottapp.app.shared.generated.resources.login_sign_in_cta
import ottapp.app.shared.generated.resources.login_subtitle_register
import ottapp.app.shared.generated.resources.login_subtitle_sign_in
import ottapp.app.shared.generated.resources.login_switch_to_register
import ottapp.app.shared.generated.resources.login_switch_to_sign_in
import ottapp.app.shared.generated.resources.login_title
import ottapp.app.shared.generated.resources.splash_brand_name

@Composable
fun LoginScreen(
    onNavigateHome: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToHome -> onNavigateHome()
            }
        }
    }

    LoginContent(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
internal fun LoginContent(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
) {
    val isRegister = state.mode == LoginMode.Register

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OttColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = OttDimens.ScreenPaddingHorizontal,
                vertical = OttDimens.SectionSpacing,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.splash_brand_name),
            color = OttColors.Accent,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(OttDimens.ContentGap))
        Text(
            text = stringResource(Res.string.login_title),
            color = OttColors.OnBackground,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(OttDimens.ItemSpacing))
        Text(
            text = stringResource(
                if (isRegister) {
                    Res.string.login_subtitle_register
                } else {
                    Res.string.login_subtitle_sign_in
                },
            ),
            color = OttColors.OnSurfaceMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))

        if (isRegister) {
            LoginField(
                value = state.displayName,
                onValueChange = { onAction(LoginAction.DisplayNameChanged(it)) },
                label = stringResource(Res.string.login_display_name_label),
                enabled = !state.isSubmitting,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
            )
            Spacer(modifier = Modifier.height(OttDimens.ContentGap))
        }

        LoginField(
            value = state.email,
            onValueChange = { onAction(LoginAction.EmailChanged(it)) },
            label = stringResource(Res.string.login_email_label),
            enabled = !state.isSubmitting,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )
        Spacer(modifier = Modifier.height(OttDimens.ContentGap))
        LoginField(
            value = state.password,
            onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
            label = stringResource(Res.string.login_password_label),
            enabled = !state.isSubmitting,
            isPassword = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = if (isRegister) ImeAction.Next else ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { if (!isRegister) onAction(LoginAction.Submit) },
            ),
        )

        if (isRegister) {
            Spacer(modifier = Modifier.height(OttDimens.ContentGap))
            LoginField(
                value = state.confirmPassword,
                onValueChange = { onAction(LoginAction.ConfirmPasswordChanged(it)) },
                label = stringResource(Res.string.login_confirm_password_label),
                enabled = !state.isSubmitting,
                isPassword = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onAction(LoginAction.Submit) },
                ),
            )
        }

        state.error?.let { error ->
            Spacer(modifier = Modifier.height(OttDimens.ContentGap))
            Text(
                text = loginErrorText(error),
                color = OttColors.Error,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(OttDimens.SectionSpacing))

        Button(
            onClick = { onAction(LoginAction.Submit) },
            enabled = !state.isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = OttDimens.MinTouchTarget),
            colors = ButtonDefaults.buttonColors(
                containerColor = OttColors.Accent,
                contentColor = OttColors.Background,
                disabledContainerColor = OttColors.Accent.copy(alpha = 0.4f),
                disabledContentColor = OttColors.Background.copy(alpha = 0.7f),
            ),
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(
                    color = OttColors.Background,
                    strokeWidth = OttDimens.ItemSpacing / 4,
                    modifier = Modifier.height(OttDimens.ContentGap + OttDimens.ItemSpacing),
                )
            } else {
                Text(
                    text = stringResource(
                        if (isRegister) {
                            Res.string.login_register_cta
                        } else {
                            Res.string.login_sign_in_cta
                        },
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(OttDimens.ItemSpacing))

        TextButton(
            onClick = { onAction(LoginAction.ToggleMode) },
            enabled = !state.isSubmitting,
            modifier = Modifier.heightIn(min = OttDimens.MinTouchTarget),
        ) {
            Text(
                text = stringResource(
                    if (isRegister) {
                        Res.string.login_switch_to_sign_in
                    } else {
                        Res.string.login_switch_to_register
                    },
                ),
                color = OttColors.Accent,
            )
        }
    }
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        visualTransformation = if (isPassword) {
            PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = OttColors.OnBackground,
            unfocusedTextColor = OttColors.OnBackground,
            disabledTextColor = OttColors.OnSurfaceMuted,
            focusedBorderColor = OttColors.Accent,
            unfocusedBorderColor = OttColors.OnSurfaceMuted.copy(alpha = 0.45f),
            focusedLabelColor = OttColors.Accent,
            unfocusedLabelColor = OttColors.OnSurfaceMuted,
            cursorColor = OttColors.Accent,
            focusedContainerColor = OttColors.Surface,
            unfocusedContainerColor = OttColors.Surface,
            disabledContainerColor = OttColors.Surface,
        ),
    )
}

@Composable
private fun loginErrorText(error: LoginUiError): String = when (error) {
    LoginUiError.RequiredFields -> stringResource(Res.string.login_error_required)
    LoginUiError.PasswordMismatch -> stringResource(Res.string.login_error_password_mismatch)
    LoginUiError.PasswordTooShort -> stringResource(Res.string.login_error_password_too_short)
    LoginUiError.Network -> stringResource(Res.string.login_error_network)
    LoginUiError.Unauthorized -> stringResource(Res.string.login_error_unauthorized)
    LoginUiError.Generic -> stringResource(Res.string.login_error_generic)
    is LoginUiError.ServerMessage -> error.message
}

@Preview
@Composable
private fun PreviewLoginContentSignIn() {
    MaterialTheme {
        LoginContent(
            state = LoginState(),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun PreviewLoginContentRegister() {
    MaterialTheme {
        LoginContent(
            state = LoginState(mode = LoginMode.Register),
            onAction = {},
        )
    }
}
