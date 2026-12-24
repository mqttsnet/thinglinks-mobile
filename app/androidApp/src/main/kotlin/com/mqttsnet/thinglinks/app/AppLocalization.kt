package com.mqttsnet.thinglinks.app

import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.core.locale.Localization
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.platform.LanguageSettings
import com.mqttsnet.thinglinks.strings.R

/** 共享逻辑要用的语言和文字 */
class AppLocalization(private val languages: LanguageSettings) : Localization {
    override val language: AppLanguage get() = languages.current

    override fun message(kind: ApiErrorKind): String = languages.localized().getString(
        when (kind) {
            ApiErrorKind.OFFLINE -> R.string.error_offline
            ApiErrorKind.UNAVAILABLE -> R.string.error_unavailable
            ApiErrorKind.SIGNED_OUT -> R.string.auth_expired
            ApiErrorKind.FORBIDDEN -> R.string.error_forbidden
            ApiErrorKind.BUSINESS -> R.string.error_failed
        },
    )
}
