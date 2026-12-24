package com.mqttsnet.thinglinks.contract

import com.mqttsnet.thinglinks.core.log.Analytics
import com.mqttsnet.thinglinks.core.log.AnalyticsSink
import com.mqttsnet.thinglinks.core.log.CrashReport
import com.mqttsnet.thinglinks.core.log.CrashReporter
import com.mqttsnet.thinglinks.core.log.CrashSink
import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.log.LogLevel
import com.mqttsnet.thinglinks.core.log.LogSink
import com.mqttsnet.thinglinks.core.network.AppEnvironment
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.startup.PrivacyConsentStore
import com.mqttsnet.thinglinks.core.startup.StartupPhase
import com.mqttsnet.thinglinks.core.startup.StartupRegistry
import kotlinx.serialization.Serializable
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/** 底层能力，用例和小程序共用 */
class FoundationContractTest {
    private val logs = mutableListOf<String>()
    private val recorder = object : LogSink {
        override fun write(level: LogLevel, tag: String, message: String) {
            logs += "$level $tag $message"
        }
    }

    @AfterTest
    fun reset() {
        Log.sink = null
        Log.minimum = LogLevel.DEBUG
        CrashReporter.setUser(null)
        CrashReporter.install(null)
        Analytics.install(null)
    }

    @Serializable
    private data class RedactionCase(val name: String, val text: String, val expected: String)

    @Test
    fun redaction() {
        Log.sink = recorder
        contractCases<RedactionCase>("log-redaction.json").forEach {
            logs.clear()
            Log.info("t", it.text)
            assertEquals(listOf("INFO t ${it.expected}"), logs, it.name)
        }
    }

    @Serializable
    private data class StartupCase(
        val name: String,
        val policy: String,
        val saved: String?,
        val steps: List<List<String>>,
        val failing: List<String>,
        val ran: List<String>,
        val consented: Boolean,
        val savedAfter: String?,
    )

    @Test
    fun startup() = contractCases<StartupCase>("startup.json").forEach { case ->
        var saved = case.saved
        val ran = mutableListOf<String>()
        val registry = StartupRegistry(
            object : PrivacyConsentStore {
                override fun load() = saved
                override fun save(version: String) {
                    saved = version
                }
            },
            case.policy,
        )
        case.steps.forEach { step ->
            when (step[0]) {
                "register" -> registry.register(step[1], StartupPhase.valueOf(step[2].uppercase().replace('-', '_'))) {
                    ran += step[1]
                    if (step[1] in case.failing) error("failed")
                }
                "start" -> registry.start()
                "agree" -> registry.agree()
            }
        }
        assertEquals(case.ran, ran, case.name)
        assertEquals(case.consented, registry.consented.value, case.name)
        assertEquals(case.savedAfter, saved, case.name)
    }

    @Test
    fun hidesDebugLogsBelowMinimum() {
        Log.sink = recorder
        Log.minimum = LogLevel.INFO
        Log.debug("t", "a")
        Log.error("t", "b", IllegalStateException("token=abc"))
        assertEquals(listOf("ERROR t b：IllegalStateException token=***"), logs)
    }

    @Test
    fun reportsCrashesOnlyAfterInstalled() {
        val reports = mutableListOf<CrashReport>()
        val users = mutableListOf<String?>()
        CrashReporter.setUser("1")
        CrashReporter.record(IllegalStateException("early"))
        CrashReporter.install(object : CrashSink {
            override fun record(report: CrashReport) {
                reports += report
            }
            override fun setUser(id: String?) {
                users += id
            }
        })
        CrashReporter.record(IllegalStateException("password=abc"), mapOf("mobile" to "13800000000"))
        // 装上之前设置的用户要补上，之前的错误不补
        assertEquals(listOf<String?>("1"), users)
        assertEquals(listOf("password=***"), reports.map { it.message })
        assertEquals(mapOf("mobile" to "138****0000"), reports.single().context)
        assertFalse("abc" in reports.single().stack)
    }

    @Test
    fun tracksOnlyValidNames() {
        val events = mutableListOf<String>()
        Analytics.track("early")
        Analytics.install(object : AnalyticsSink {
            override fun track(event: String, properties: Map<String, String>) {
                events += "$event $properties"
            }
        })
        Analytics.track("Bad-Name")
        Analytics.track("bind_device", mapOf("Mobile" to "x"))
        Analytics.track("bind_device", mapOf("from" to "13800000000"))
        Analytics.screen("home")
        assertEquals(listOf("bind_device {from=138****0000}", "screen_view {screen=home}"), events)
    }

    @Test
    fun productionRequiresHttps() {
        assertEquals(AppEnvironment.PROD, AppEnvironment.of("prod"))
        assertFailsWith<IllegalArgumentException> { AppEnvironment.of("staging") }
        assertFailsWith<IllegalArgumentException> { ClientConfig("http://test", "id", "secret", AppEnvironment.PROD) }
        ClientConfig("https://test", "id", "secret", AppEnvironment.PROD)
        ClientConfig("http://test", "id", "secret")
    }
}
