package com.mqttsnet.thinglinks.app

import com.mqttsnet.thinglinks.feature.version.SkippedVersionStore
import com.mqttsnet.thinglinks.feature.version.UpdateAdvice
import com.mqttsnet.thinglinks.feature.version.VersionChecker
import com.mqttsnet.thinglinks.feature.version.VersionPolicy
import com.mqttsnet.thinglinks.feature.version.VersionSource
import com.mqttsnet.thinglinks.testing.ServerTest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 每 6 小时最多查一次，跳过的版本不再提醒 */
class UpdateReminderTest : ServerTest() {
    private class Skipped : SkippedVersionStore {
        var value: String? = null

        override fun load() = value

        override fun save(version: String) {
            value = version
        }
    }

    @Test
    fun updates() = test {
        var policy = VersionPolicy("1.2.0")
        var fetched = 0
        var time = 0L
        val skipped = Skipped()
        val source = object : VersionSource {
            override suspend fun fetch(): VersionPolicy {
                fetched++
                return policy
            }
        }
        val reminder = UpdateReminder(VersionChecker("1.0.0", source, skipped), this) { time }
        reminder.check()
        reminder.check()
        assertEquals(UpdateAdvice.OPTIONAL, reminder.update.first { it != null }?.advice)
        assertEquals(1, fetched)
        reminder.later()
        assertNull(reminder.update.value)
        time += 6 * 3_600_000L - 1
        reminder.check()
        delay(50)
        assertEquals(1, fetched, "不到 6 小时")
        time += 1
        reminder.check()
        reminder.update.first { it != null }
        reminder.skip()
        assertNull(reminder.update.value)
        assertEquals("1.2.0", skipped.value)
        time += 6 * 3_600_000L
        reminder.check()
        until("再查") { fetched == 3 }
        delay(50)
        assertNull(reminder.update.value, "跳过的不再提醒")
        policy = VersionPolicy("1.3.0", minimum = "1.1.0")
        time += 6 * 3_600_000L
        reminder.check()
        assertEquals(UpdateAdvice.REQUIRED, reminder.update.first { it != null }?.advice)
    }
}
