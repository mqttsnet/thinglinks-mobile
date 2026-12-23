package com.mqttsnet.thinglinks.platform

import android.util.Log
import com.mqttsnet.thinglinks.core.log.LogLevel
import com.mqttsnet.thinglinks.core.log.LogSink

/** 写到系统日志。统一加前缀，用 `adb logcat | grep thinglinks` 就能找到 */
class LogcatSink : LogSink {
    override fun write(level: LogLevel, tag: String, message: String) {
        val priority = when (level) {
            LogLevel.DEBUG -> Log.DEBUG
            LogLevel.INFO -> Log.INFO
            LogLevel.WARN -> Log.WARN
            LogLevel.ERROR -> Log.ERROR
        }
        Log.println(priority, "thinglinks.$tag", message)
    }
}
