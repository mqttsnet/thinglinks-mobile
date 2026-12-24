package com.mqttsnet.thinglinks.push

import com.mqttsnet.thinglinks.feature.open.NotificationTarget
import com.mqttsnet.thinglinks.feature.open.NotificationType
import com.mqttsnet.thinglinks.feature.open.OpenTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class PushChannelTest {
    @Test
    fun choosesOnePushChannel() {
        class Channel(override val manufacturers: Set<String>) : PushChannel {
            override fun provider(context: android.content.Context) = throw UnsupportedOperationException()
        }
        val huawei = Channel(setOf("HUAWEI"))
        val any = Channel(emptySet())
        assertSame(huawei, choose(listOf(any, huawei), "Huawei"), "有专用的就不用通用的")
        assertSame(any, choose(listOf(huawei, any), "Xiaomi"))
        assertNull(choose(listOf(huawei), "Xiaomi"))
        assertNull(choose(emptyList(), "HUAWEI"))
    }

    /** 点通知和点链接走同一条路 */
    @Test
    fun noticeLinkRoundTrip() {
        NotificationType.entries.forEach { type ->
            val target = NotificationTarget("9 1&x=1", "8", "b/+=1", type)
            assertEquals<OpenTarget?>(OpenTarget.Notification(target), OpenTarget.parse(noticeLink(target)))
        }
    }
}
