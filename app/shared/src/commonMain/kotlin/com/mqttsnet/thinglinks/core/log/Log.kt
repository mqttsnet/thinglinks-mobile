package com.mqttsnet.thinglinks.core.log

import kotlin.concurrent.Volatile

public enum class LogLevel { DEBUG, INFO, WARN, ERROR }

/** 日志写到哪里。收到的内容已经脱敏 */
public interface LogSink {
    public fun write(level: LogLevel, tag: String, message: String)
}

/** 统一的日志入口。脱敏在这里做，换成任何 [LogSink] 都绕不过去 */
public object Log {
    /** 装上之前的日志直接丢弃 */
    @Volatile
    public var sink: LogSink? = null

    /** 生产环境设为 [LogLevel.INFO]，不输出调试日志 */
    @Volatile
    public var minimum: LogLevel = LogLevel.DEBUG

    public fun debug(tag: String, message: String): Unit = write(LogLevel.DEBUG, tag, message, null)
    public fun info(tag: String, message: String): Unit = write(LogLevel.INFO, tag, message, null)
    public fun warn(tag: String, message: String, error: Throwable? = null): Unit = write(LogLevel.WARN, tag, message, error)
    public fun error(tag: String, message: String, error: Throwable? = null): Unit = write(LogLevel.ERROR, tag, message, error)

    private fun write(level: LogLevel, tag: String, message: String, error: Throwable?) {
        val target = sink ?: return
        if (level < minimum) return
        val reason = error?.let { "：${it::class.simpleName} ${it.message.orEmpty()}" }.orEmpty()
        target.write(level, tag, redact(message + reason))
    }
}
