package com.mqttsnet.thinglinks.ui

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.platform.LanguageSettings

/** 由应用入口提供，预览里没有 */
val LocalLanguages = staticCompositionLocalOf<LanguageSettings?> { null }

/** 界面正在用的语言。平台配置的文字按它选翻译 */
val currentLanguage: AppLanguage
    @Composable @ReadOnlyComposable
    get() = LocalConfiguration.current.language

private val Configuration.language get() = AppLanguage.resolve(chosen = null, List(locales.size()) { locales[it].toLanguageTag() })
