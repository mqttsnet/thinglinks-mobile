package com.mqttsnet.thinglinks.feature.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLCodeField
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.component.TLTextFieldKeyboard
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.AccountScaffold
import com.mqttsnet.thinglinks.ui.EnvironmentBadge
import com.mqttsnet.thinglinks.ui.rememberToast

@Composable
fun SignInScreen(model: SignInViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    BackHandler(enabled = state.verifying, onBack = model::changeMobile)
    AccountScaffold(
        illustration = if (state.verifying) TLIllustrations.Code else TLIllustrations.SignIn,
        title = stringResource(R.string.auth_sign_in_title),
        message = when {
            state.verifying -> stringResource(R.string.auth_code_sent, state.sentTo)
            model.expired -> stringResource(R.string.auth_expired)
            else -> stringResource(R.string.auth_sign_in_subtitle)
        },
        onBack = if (state.verifying) model::changeMobile else null,
        toast = rememberToast(model.submission),
        footer = { EnvironmentBadge() },
    ) {
        if (state.verifying) CodeStep(state, pending, model) else MobileStep(state, pending, model)
    }
}

@Composable
private fun ColumnScope.MobileStep(state: SignInState, pending: Any?, model: SignInViewModel) {
    TLTextField(
        label = stringResource(R.string.auth_mobile_label),
        value = state.mobile,
        onValueChange = model::setMobile,
        placeholder = stringResource(R.string.auth_mobile_placeholder),
        error = if (state.mobileInvalid) stringResource(R.string.auth_mobile_invalid) else null,
        keyboard = TLTextFieldKeyboard.Number,
        maxLength = 11,
    )
    TLButton(stringResource(R.string.auth_code_send), model::sendCode, Modifier.fillMaxWidth(), loading = pending == SignInViewModel.SEND)
}

@Composable
private fun ColumnScope.CodeStep(state: SignInState, pending: Any?, model: SignInViewModel) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(focus) { focus.requestFocus() }
    TLCodeField(
        label = stringResource(R.string.auth_code_label),
        value = state.code,
        onValueChange = model::setCode,
        modifier = Modifier.focusRequester(focus),
        length = SignInViewModel.CODE_LENGTH,
        error = state.codeError,
    )
    // 填满会自动提交，按钮用来显示进度，以及断网后重试
    TLButton(
        stringResource(R.string.auth_sign_in_title),
        model::signIn,
        Modifier.fillMaxWidth(),
        enabled = state.code.length == SignInViewModel.CODE_LENGTH,
        loading = pending == SignInViewModel.SIGN_IN,
    )
    val colors = ButtonDefaults.textButtonColors(contentColor = TLTheme.colors.brand)
    TextButton(model::sendCode, enabled = state.countdown == 0 && pending == null, colors = colors) {
        Text(if (state.countdown > 0) stringResource(R.string.auth_code_countdown, state.countdown) else stringResource(R.string.auth_code_resend))
    }
    TextButton(model::changeMobile, colors = colors) { Text(stringResource(R.string.auth_mobile_change)) }
}
