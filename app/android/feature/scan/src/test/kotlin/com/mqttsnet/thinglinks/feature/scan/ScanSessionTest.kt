package com.mqttsnet.thinglinks.feature.scan

import com.mqttsnet.thinglinks.feature.open.OpenTarget
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ScanSessionTest {
    @Test
    fun scanning() {
        var time = 0L
        val found = mutableListOf<OpenTarget>()
        var invalid = 0
        val session = ScanSession(found::add, { invalid++ }, { time })
        repeat(20) {
            session.found("https://example.com")
            time += 100
        }
        assertEquals(1, invalid, "同一张码每一帧都会识别到，只提示一次")
        session.found("其他内容")
        assertEquals(2, invalid)
        time += 4_000
        session.found("其他内容")
        assertEquals(3, invalid, "还对着它，隔一会儿再提示")
        val code = """{"scene":"spaceInvitation","tenantId":"7","token":"t-1"}"""
        repeat(3) { session.found(code) }
        session.found("其他内容")
        assertEquals(listOf<OpenTarget>(OpenTarget.Invitation(SpaceInvitationCode("7", "t-1"))), found)
        assertEquals(3, invalid)
        ScanSession(found::add, { invalid++ }).found("""{"scene":"deviceClaim","tenantId":"7","code":"ABCD23456789"}""")
        assertIs<OpenTarget.DeviceClaim>(found.last(), "绑定码也认识")
    }
}
