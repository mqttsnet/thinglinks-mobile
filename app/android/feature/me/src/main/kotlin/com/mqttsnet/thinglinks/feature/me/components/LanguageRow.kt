package com.mqttsnet.thinglinks.feature.me.components

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLOption
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.ChoiceRow
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.LocalLanguages

/** 切换界面语言，马上生效 */
@Composable
internal fun LanguageRow() {
    val languages = LocalLanguages.current
    val activity = LocalActivity.current
    // 界面不一定会重建，例如从“跟随系统”改成和系统一样的语言
    var chosen by remember(languages) { mutableStateOf(languages?.chosen) }
    val options = listOf(TLOption<AppLanguage?>(null, stringResource(R.string.me_language_system))) + AppLanguage.entries.map { TLOption(it, it.label) }
    fun choose(language: AppLanguage?) {
        chosen = language
        languages?.choose(language, activity)
    }
    ChoiceRow(stringResource(R.string.me_language), options, chosen, ::choose, leading = { IconBadge(TLIcons.Globe) })
}

/** 用这种语言自己的写法，看不懂当前语言的人也能找到 */
private val AppLanguage.label
    get() = when (this) {
        AppLanguage.CHINESE -> "简体中文"
        AppLanguage.ENGLISH -> "English"
    }

@Preview
@Composable
private fun LanguageRowPreview() = TLTheme { TLCard { LanguageRow() } }
