package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.core.network.AppEnvironment
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R

data class AppInfo(val environment: AppEnvironment, val version: String)

/** 打包时就定下来的信息，由应用入口提供 */
val LocalAppInfo = staticCompositionLocalOf { AppInfo(AppEnvironment.PROD, "") }

/** 版本号，开发和测试环境带上环境名 */
@Composable
fun AppInfo.label(): String {
    val text = when (environment) {
        AppEnvironment.DEV -> R.string.environment_dev
        AppEnvironment.TEST -> R.string.environment_test
        AppEnvironment.PROD -> R.string.about_version
    }
    return stringResource(text, version)
}

/** 标出开发和测试环境，避免把测试包当成正式包。正式包不显示 */
@Composable
fun EnvironmentBadge(modifier: Modifier = Modifier, info: AppInfo = LocalAppInfo.current) {
    if (info.environment == AppEnvironment.PROD) return
    Text(
        info.label(),
        modifier.fillMaxWidth().padding(TLSize.space3),
        color = TLTheme.colors.textSecondary,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
    )
}

@Preview
@Composable
private fun EnvironmentBadgePreview() = TLTheme { EnvironmentBadge(info = AppInfo(AppEnvironment.DEV, "0.1.0")) }

@Preview
@Composable
private fun EnvironmentBadgeDarkPreview() = TLTheme(dark = true) { EnvironmentBadge(info = AppInfo(AppEnvironment.TEST, "0.1.0")) }
