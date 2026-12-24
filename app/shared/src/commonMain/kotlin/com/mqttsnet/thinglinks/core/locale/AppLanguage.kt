package com.mqttsnet.thinglinks.core.locale

/** 界面支持的语言。[code] 和平台的写法一致 */
public enum class AppLanguage(public val code: String) {
    CHINESE("zh-CN"),
    ENGLISH("en-US"),
    ;

    public companion object {
        /**
         * 规则由 contracts/cases/languages.json 约束。
         *
         * @param chosen 用户在 App 里选过的，没有选过时为 null，跟随系统
         * @param system 系统语言，按用户的偏好排列
         */
        public fun resolve(chosen: String?, system: List<String>): AppLanguage = entries.find { it.code == chosen }
            ?: system.firstNotNullOfOrNull { tag -> entries.find { it.code.substringBefore('-') == tag.substringBefore('-').substringBefore('_').lowercase() } }
            ?: CHINESE
    }
}
