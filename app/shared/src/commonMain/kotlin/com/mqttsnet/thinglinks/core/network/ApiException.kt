package com.mqttsnet.thinglinks.core.network

public enum class ApiErrorKind {
    /** 连不上网络 */
    OFFLINE,

    /** 连上了，但返回的不是约定的内容，例如网关的错误页面 */
    UNAVAILABLE,
    SIGNED_OUT,
    FORBIDDEN,
    BUSINESS,
}

/** 请求失败。界面按 [kind] 选择展示方式，[message] 可以直接展示给用户。 */
public class ApiException(
    public val kind: ApiErrorKind,
    override val message: String,
    public val code: Int? = null,
    cause: Throwable? = null,
) : Exception(message, cause)
