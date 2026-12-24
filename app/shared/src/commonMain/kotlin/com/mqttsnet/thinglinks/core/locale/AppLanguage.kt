package com.mqttsnet.thinglinks.core.locale

/** 界面支持的语言。[code] 和平台的写法一致 */
public enum class AppLanguage(public val code: String) {
    CHINESE("zh-CN"),
    ENGLISH("en-US"),
    ;

    /**
     * 服务端的时间（`yyyy-MM-dd HH:mm:ss`）用这种语言怎么写，不带秒。服务端没有给时区，所以不换算；看不懂时原样返回。
     * 规则由 contracts/cases/date-times.json 约束
     */
    public fun dateTime(text: String): String {
        val (year, month, day, time) = DATE_TIME.find(text)?.destructured ?: return text
        val name = MONTHS.getOrNull(month.toInt() - 1) ?: return text
        return when (this) {
            CHINESE -> "$year-$month-$day $time"
            ENGLISH -> "$name ${day.toInt()}, $year, $time"
        }
    }

    public companion object {
        private val DATE_TIME = Regex("""^(\d{4})-(\d{2})-(\d{2})[ T](\d{2}:\d{2})""")
        private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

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
