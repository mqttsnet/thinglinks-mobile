package com.mqttsnet.thinglinks.core.network

/** 打包时选定，运行中不能切换。[code] 和构建配置里的名称一致 */
public enum class AppEnvironment(public val code: String) {
    DEV("dev"),
    TEST("test"),
    PROD("prod"),
    ;

    /** 界面上要不要标出环境，避免把测试包当成正式包 */
    public val visible: Boolean get() = this != PROD

    public companion object {
        /** 名称写错时直接报错，不能悄悄当成其他环境 */
        public fun of(code: String): AppEnvironment = entries.find { it.code == code } ?: throw IllegalArgumentException("没有这个环境：$code")
    }
}
