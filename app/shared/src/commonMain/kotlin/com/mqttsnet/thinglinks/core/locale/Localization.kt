package com.mqttsnet.thinglinks.core.locale

import com.mqttsnet.thinglinks.core.network.ApiErrorKind

/** 界面的语言，和共享逻辑要给用户看的文字，由两端提供。切换语言后，下一次用到时就是新的 */
public interface Localization {
    /** 每个请求都会带上，服务端按它翻译错误提示 */
    public val language: AppLanguage

    /** 服务端没有给出原因时的提示 */
    public fun message(kind: ApiErrorKind): String
}
