package com.mqttsnet.thinglinks.core.log

import kotlin.concurrent.Volatile

/**
 * 一次错误。文字都已经脱敏。
 *
 * @property fatal 导致应用退出，而不是已经处理过的
 */
public data class CrashReport(val type: String, val message: String, val stack: String, val context: Map<String, String>, val fatal: Boolean)

/** 崩溃收集的实现。只能在用户同意隐私政策后装上，见 StartupRegistry */
public interface CrashSink {
    public fun record(report: CrashReport)
    public fun setUser(id: String?)
}

/** 统一的错误上报入口。没有装上实现时只写日志 */
public object CrashReporter {
    // 没有捕获的错误可能来自任何线程
    @Volatile
    private var sink: CrashSink? = null

    @Volatile
    private var user: String? = null

    /** 传入 null 表示停用 */
    public fun install(sink: CrashSink?) {
        this.sink = sink
        sink?.setUser(user)
    }

    /** 退出登录时传入 null */
    public fun setUser(id: String?) {
        user = id
        sink?.setUser(id)
    }

    /** 记录已经处理过的错误，不影响用户继续使用 */
    public fun record(error: Throwable, context: Map<String, String> = emptyMap()) {
        report(error, context, fatal = false)
    }

    /** 没有捕获的错误，应用马上会退出 */
    public fun recordFatal(error: Throwable) {
        report(error, emptyMap(), fatal = true)
    }

    private fun report(error: Throwable, context: Map<String, String>, fatal: Boolean) =
        record(error::class.simpleName.orEmpty(), error.message.orEmpty(), error.stackTraceToString(), context, fatal)

    /** 不是 Kotlin 的错误用这个，例如 iOS 的系统异常 */
    public fun record(type: String, message: String, stack: String, context: Map<String, String>, fatal: Boolean) {
        Log.error("crash", "记录错误：$type $message")
        sink?.record(CrashReport(type, redact(message), redact(stack), context.mapValues { redact(it.value) }, fatal))
    }
}

/** 埋点的实现。只能在用户同意隐私政策后装上，见 StartupRegistry */
public interface AnalyticsSink {
    public fun track(event: String, properties: Map<String, String>)
}

/** 统一的埋点入口。没有装上实现时直接丢弃，不缓存 */
public object Analytics {
    private val NAME = Regex("[a-z][a-z0-9_]{0,39}")

    @Volatile
    private var sink: AnalyticsSink? = null

    /** 传入 null 表示停用 */
    public fun install(sink: AnalyticsSink?) {
        this.sink = sink
    }

    /** 事件名和属性名只能用小写字母、数字和下划线，不合规的丢弃并记日志 */
    public fun track(event: String, properties: Map<String, String> = emptyMap()) {
        val invalid = (properties.keys + event).filterNot(NAME::matches)
        if (invalid.isNotEmpty()) return Log.warn("analytics", "名称不合规：${invalid.joinToString()}")
        sink?.track(event, properties.mapValues { redact(it.value) })
    }

    public fun screen(name: String): Unit = track("screen_view", mapOf("screen" to name))
}
