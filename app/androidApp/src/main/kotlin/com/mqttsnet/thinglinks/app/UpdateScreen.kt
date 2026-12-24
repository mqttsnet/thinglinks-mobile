package com.mqttsnet.thinglinks.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLDialog
import com.mqttsnet.thinglinks.designsystem.component.TLDialogAction
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.version.VersionPolicy
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.AccountScaffold

/** 必须更新才能继续使用，整页显示，没有返回 */
@Composable
internal fun UpdateScreen(policy: VersionPolicy) {
    val toast = rememberToastState()
    val open = rememberUpdateAction(policy, toast)
    AccountScaffold(TLIllustrations.SignIn, stringResource(R.string.update_title, policy.latest), stringResource(R.string.update_required), toast = toast) {
        policy.notes?.ifBlank { null }?.let { Text(it, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium) }
        TLButton(stringResource(R.string.update_action), open, Modifier.fillMaxWidth())
    }
}

/**
 * 可以不更新的提醒。点弹窗外面关掉，算“以后再说”
 *
 * @param toast 弹窗关掉后才提示打不开，所以由外面提供
 */
@Composable
internal fun UpdateDialog(policy: VersionPolicy, toast: TLToastState, onLater: () -> Unit, onSkip: () -> Unit) {
    val open = rememberUpdateAction(policy, toast)
    val update = TLDialogAction(stringResource(R.string.update_action)) {
        onLater()
        open()
    }
    TLDialog(
        stringResource(R.string.update_title, policy.latest),
        listOf(update, TLDialogAction(stringResource(R.string.update_skip), onClick = onSkip)),
        onCancel = onLater,
        message = policy.notes?.ifBlank { null },
        cancel = stringResource(R.string.update_later),
    )
}

/** 服务端没有给下载地址，或者地址不是 https 时，打开应用商店里本应用的页面 */
@Composable
private fun rememberUpdateAction(policy: VersionPolicy, toast: TLToastState): () -> Unit {
    val browser = LocalUriHandler.current
    val url = policy.url?.takeIf { it.startsWith("https://") } ?: "market://details?id=${LocalContext.current.packageName}"
    val failed = stringResource(R.string.common_open_failed)
    return { if (!browser.open(url)) toast.show(failed) }
}

@Preview
@Composable
private fun UpdateScreenPreview() = TLTheme { UpdateScreen(VersionPolicy("1.2.0", minimum = "1.0.0", notes = "修复已知问题")) }

@Preview
@Composable
private fun UpdateDialogPreview() = TLTheme(dark = true) { UpdateDialog(VersionPolicy("1.2.0", notes = "修复已知问题"), rememberToastState(), {}, {}) }
