package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.core.locale.Localization
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ClientConfig

/** 测试用的配置。提示只写错误类型，方便看出是哪一种 */
internal fun testConfig(language: AppLanguage = AppLanguage.CHINESE) = ClientConfig(
    "http://test",
    "id",
    "secret",
    object : Localization {
        override val language = language
        override fun message(kind: ApiErrorKind) = kind.name
    },
)
