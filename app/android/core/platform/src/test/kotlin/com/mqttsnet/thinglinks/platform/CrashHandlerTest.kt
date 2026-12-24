package com.mqttsnet.thinglinks.platform

import com.mqttsnet.thinglinks.core.log.CrashReport
import com.mqttsnet.thinglinks.core.log.CrashReporter
import com.mqttsnet.thinglinks.core.log.CrashSink
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** 先上报再交给系统，上报出错也不影响 */
class CrashHandlerTest {
    private val events = mutableListOf<String>()
    private val previous = Thread.UncaughtExceptionHandler { _, error -> events += "系统：${error.message}" }

    @AfterTest
    fun clean() = CrashReporter.install(null)

    private fun sink(record: (CrashReport) -> Unit) = object : CrashSink {
        override fun record(report: CrashReport) = record(report)

        override fun setUser(id: String?) = Unit
    }

    @Test
    fun reportsThenCrashes() {
        CrashReporter.install(sink { events += "上报：${it.message} ${it.fatal}" })
        CrashHandler(previous).uncaughtException(Thread.currentThread(), IllegalStateException("password=abc123"))
        assertEquals(2, events.size)
        assertEquals("上报：password=*** true", events[0])
        assertEquals("系统：password=abc123", events[1], "原来的处理器拿到原始异常")
    }

    @Test
    fun stillCrashesWhenReportingFails() {
        CrashReporter.install(sink { throw OutOfMemoryError() })
        CrashHandler(previous).uncaughtException(Thread.currentThread(), RuntimeException("原因"))
        assertEquals(listOf("系统：原因"), events)
    }

    @Test
    fun withoutSink() {
        CrashHandler(previous).uncaughtException(Thread.currentThread(), RuntimeException("原因"))
        assertEquals(listOf("系统：原因"), events)
        CrashHandler(null).uncaughtException(Thread.currentThread(), RuntimeException())
    }
}
