package com.mqttsnet.thinglinks.feature.me.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.ListScaffold
import com.mqttsnet.thinglinks.ui.rememberLinkOpener

/**
 * 一个组件的版权声明和协议全文
 *
 * @param paragraphs 协议全文，是英文原文，不翻译
 */
@Composable
fun LicenseScreen(license: License, paragraphs: List<String>, onBack: () -> Unit) {
    val toast = rememberToastState()
    val openLink = rememberLinkOpener(toast)
    ListScaffold(license.name, onBack = onBack, toast = toast) {
        item {
            TLCard {
                Column(Modifier.fillMaxWidth().padding(TLSize.space4), Arrangement.spacedBy(TLSize.space1)) {
                    Text(license.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    Text(license.summary, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    license.copyright?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                }
                TLListRow(stringResource(R.string.about_license_website), onClick = { openLink(license.url) }, leading = { IconBadge(TLIcons.Link) })
            }
        }
        items(paragraphs) {
            val style = MaterialTheme.typography.bodySmall.copy(localeList = LocaleList("en"))
            Text(it, Modifier.padding(horizontal = TLSize.space1), color = TLTheme.colors.textSecondary, style = style)
        }
    }
}

@Preview
@Composable
private fun LicensePreview() = TLTheme { LicenseScreen(SAMPLE, listOf("Permission is hereby granted, free of charge, to any person obtaining a copy."), {}) }

@Preview(fontScale = 2f)
@Composable
private fun LicenseDarkPreview() = TLTheme(dark = true) { LicenseScreen(SAMPLE, listOf("Permission is hereby granted."), {}) }
