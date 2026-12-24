package com.mqttsnet.thinglinks.platform.capability

import kotlinx.coroutines.runBlocking
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** 没有接入的能力返回“不支持”，不会出错 */
class CapabilityTest {
    @Test
    fun nothingIsAvailableByDefault() = runBlocking {
        val all = PlatformCapabilities()
        assertFalse(all.wechat.available || all.bluetooth.available || all.map.available || all.media.available || all.voice.available)
        listOf<CapabilityResult<*>>(
            all.wechat.authorize(), all.wechat.share(ShareContent("标题", "https://example.com")), all.bluetooth.scan(emptyList()), all.bluetooth.connect("1"),
            all.map.open(0.0, 0.0, ""), all.media.play(""), all.media.capture(), all.voice.record(), all.voice.recognize(),
        ).forEach { assertEquals<CapabilityResult<*>>(CapabilityResult.Unsupported, it) }
        all.bluetooth.stopScan()
        assertFalse("secret" in CapabilityResult.Success("secret").toString(), "授权码不能随日志输出")
    }

    @Test
    fun mapLink() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("geo:31.230400,-0.000010?q=31.230400,-0.000010(%E6%B8%A9%20%28%E4%B8%9C%29%26)", geoLink(31.2304, -0.00001, "温 (东)&"))
        } finally {
            Locale.setDefault(before)
        }
    }
}
