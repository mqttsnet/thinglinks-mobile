package com.mqttsnet.thinglinks.platform

import com.mqttsnet.thinglinks.core.log.CrashReporter

/** 没有捕获的异常先交给 [CrashReporter]，再交给原来的处理器，应用仍然正常崩溃 */
class CrashHandler internal constructor(private val previous: Thread.UncaughtExceptionHandler?) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(thread: Thread, error: Throwable) {
        try {
            CrashReporter.recordFatal(error)
        } catch (_: Throwable) {
            // 上报时再出错，不能盖住原来的崩溃
        } finally {
            previous?.uncaughtException(thread, error)
        }
    }

    companion object {
        fun install() = Thread.setDefaultUncaughtExceptionHandler(CrashHandler(Thread.getDefaultUncaughtExceptionHandler()))
    }
}
