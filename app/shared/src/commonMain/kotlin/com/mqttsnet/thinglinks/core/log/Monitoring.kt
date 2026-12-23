package com.mqttsnet.thinglinks.core.log

/** 一次错误。文字都已经脱敏 */
public data class CrashReport(val type: String, val message: String, val stack: String, val context: Map<String, String>)

/** 崩溃收集的实现。只能在用户同意隐私政策后装上，见 StartupRegistry */
public interface CrashSink {
    public fun record(report: CrashReport)
    public fun setUser(id: String?)
}

/** 统一的错误上报入口。没有装上实现时只写日志 */
public object CrashReporter {
    private var sink: CrashSink? = null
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
        Log.error("crash", "记录错误", error)
        val type = error::class.simpleName.orEmpty()
        sink?.record(CrashReport(type, redact(error.message.orEmpty()), redact(error.stackTraceToString()), context.mapValues { redact(it.value) }))
    }
}

/** 埋点的实现。只能在用户同意隐私政策后装上，见 StartupRegistry */
public interface AnalyticsSink {
    public fun track(event: String, properties: Map<String, String>)
}

/** 统一的埋点入口。没有装上实现时直接丢弃，不缓存 */
public object Analytics {
    private val NAME = Regex("[a-z][a-z0-9_]{0,39}")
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
