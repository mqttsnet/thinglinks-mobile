package com.mqttsnet.thinglinks.platform.capability

/** 使用系统能力的结果。页面只处理这四种，不判断平台 */
sealed interface CapabilityResult<out T> {
    /** 不用 data class，避免授权码随日志输出 */
    class Success<T>(val value: T) : CapabilityResult<T>

    /** 用户自己取消的，不用提示 */
    data object Cancelled : CapabilityResult<Nothing>

    /** 设备没有这项能力，或者还没有接入 */
    data object Unsupported : CapabilityResult<Nothing>
    data class Failed(val message: String) : CapabilityResult<Nothing>
}
