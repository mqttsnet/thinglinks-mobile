package com.mqttsnet.thinglinks.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.AccountScaffold

/** 没有应用能打开时返回 false，例如没有浏览器的设备 */
internal fun UriHandler.open(url: String): Boolean = runCatching { openUri(url) }.isSuccess

/** 同意隐私政策之前只显示这一页 */
@Composable
internal fun PrivacyScreen(termsUrl: String, privacyUrl: String, onAgree: () -> Unit) {
    val browser = LocalUriHandler.current
    val toast = rememberToastState()
    val missing = stringResource(R.string.privacy_missing)
    val failed = stringResource(R.string.common_open_failed)
    var declined by rememberSaveable { mutableStateOf(false) }
    fun open(url: String) = when {
        url.isEmpty() -> toast.show(missing)
        !browser.open(url) -> toast.show(failed)
        else -> Unit
    }
    AccountScaffold(TLIllustrations.SignIn, stringResource(R.string.privacy_title), stringResource(R.string.privacy_message), toast = toast) {
        Column {
            TLListRow(stringResource(R.string.privacy_terms), onClick = { open(termsUrl) })
            TLListRow(stringResource(R.string.privacy_policy), onClick = { open(privacyUrl) })
        }
        if (declined) {
            Text(
                stringResource(R.string.privacy_declined),
                Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                color = TLTheme.colors.warnText,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
        TLButton(stringResource(R.string.privacy_agree), onAgree, Modifier.fillMaxWidth())
        if (!declined) TLButton(stringResource(R.string.privacy_decline), { declined = true }, Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
    }
}

@Preview
@Composable
private fun PrivacyScreenPreview() = TLTheme { PrivacyScreen("", "", {}) }

@Preview
@Composable
private fun PrivacyScreenDarkPreview() = TLTheme(dark = true) { PrivacyScreen("", "", {}) }
