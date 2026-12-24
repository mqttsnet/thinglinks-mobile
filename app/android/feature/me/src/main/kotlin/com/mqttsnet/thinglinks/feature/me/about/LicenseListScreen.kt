package com.mqttsnet.thinglinks.feature.me.about

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.ScreenScaffold

/** 安装包里用到的全部开源组件 */
@Composable
fun LicenseListScreen(licenses: List<License>, onOpen: (License) -> Unit, onBack: () -> Unit) = ScreenScaffold(stringResource(R.string.about_licenses), onBack = onBack) {
    TLCard { licenses.forEach { TLListRow(it.name, detail = it.summary, onClick = { onOpen(it) }) } }
}

internal val License.summary get() = "$version, $license"

@Preview
@Composable
private fun LicenseListPreview() = TLTheme { LicenseListScreen(listOf(SAMPLE, SAMPLE.copy(name = "OkHttp", license = "Apache-2.0")), {}, {}) }

internal val SAMPLE = License("SLF4J API", "2.0.20", "MIT", "https://example.com", "Copyright (c) 2004-2023 QOS.ch")
