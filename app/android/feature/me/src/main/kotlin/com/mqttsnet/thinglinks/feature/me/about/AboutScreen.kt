package com.mqttsnet.thinglinks.feature.me.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLLogo
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.LocalAppInfo
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.label
import com.mqttsnet.thinglinks.ui.rememberLinkOpener

/** 版本、协议和开源许可。协议地址没有配置时传空，不显示那一行 */
@Composable
fun AboutScreen(termsUrl: String, privacyUrl: String, onOpenLicenses: () -> Unit, onBack: () -> Unit) {
    val toast = rememberToastState()
    val openLink = rememberLinkOpener(toast)
    ScreenScaffold(stringResource(R.string.about_title), onBack = onBack, toast = toast) {
        Column(Modifier.fillMaxWidth().padding(vertical = TLSize.space5), Arrangement.spacedBy(TLSize.space2), Alignment.CenterHorizontally) {
            // 名称就在下面，读屏不用读两遍
            TLLogo(Modifier.clearAndSetSemantics {})
            Text(stringResource(R.string.logo_name), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            Text(LocalAppInfo.current.label(), color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
        }
        TLCard {
            if (termsUrl.isNotEmpty()) TLListRow(stringResource(R.string.privacy_terms), onClick = { openLink(termsUrl) })
            if (privacyUrl.isNotEmpty()) TLListRow(stringResource(R.string.privacy_policy), onClick = { openLink(privacyUrl) })
            TLListRow(stringResource(R.string.about_licenses), onClick = onOpenLicenses)
        }
    }
}

@Preview
@Composable
private fun AboutPreview() = TLTheme { AboutScreen("https://example.com/terms", "https://example.com/privacy", {}, {}) }

@Preview(fontScale = 2f)
@Composable
private fun AboutDarkPreview() = TLTheme(dark = true) { AboutScreen("", "", {}, {}) }
