package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.testing.ServerTest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpaceInviteTest : ServerTest() {
    @Test
    fun invitationExpiry() {
        assertFalse(inviteExpired(createdAt = 1_000, minutes = 30, now = 1_000))
        assertFalse(inviteExpired(createdAt = 1_000, minutes = 30, now = 1_000 + 30 * 60_000 - 1))
        assertTrue(inviteExpired(createdAt = 1_000, minutes = 30, now = 1_000 + 30 * 60_000))
        assertFalse(inviteExpired(createdAt = 0, minutes = 1440, now = 23 * 3_600_000L))
    }

    @Test
    fun invite() = test {
        replies["GET /mobile/space/11"] = ok(spaceJson())
        replies["POST /mobile/space/11/invitations"] = ok("""{"id":"9","scene":"s","tenantId":"1","token":"t-1","expireTime":"2026-12-23 20:00:00"}""")
        val model = SpaceInviteViewModel(client(), "11")
        model.setAdmin(true)
        model.setExpiry(InviteExpiry.Hours24)
        model.create()
        model.submission.idle()
        assertEquals("t-1", model.state.value.invitation?.token)
        assertContains(calls.single { it.startsWith("POST") }, """{"memberType":1,"expireMinutes":1440}""")
        model.setAdmin(true)
        assertNotNull(model.state.value.invitation)
        model.setExpiry(InviteExpiry.Hours2)
        assertNull(model.state.value.invitation)
        replies["POST /mobile/space/11/invitations"] = failure(100300002, "需要空间所有者")
        model.create()
        model.submission.errors.first()
        assertFalse(model.state.value.admin)
    }

    @Test
    fun invitationExpiresAndRevokes() = test {
        replies["GET /mobile/space/11"] = ok(spaceJson())
        replies["POST /mobile/space/11/invitations"] = ok("""{"id":"9","scene":"spaceInvitation","tenantId":"1","token":"t-1","expireTime":"2099-01-01 00:00:00"}""")
        var time = 1_000_000L
        val model = SpaceInviteViewModel(client(), "11", now = { time })
        model.detail.settled()
        delay(100)
        assertEquals(0, count("POST"), "打开页面不会自动生成")
        model.create()
        model.submission.idle()
        assertEquals(SpaceInvitationCode("1", "t-1"), SpaceInvitationCode.parse(model.state.value.invitation!!.qrContent))
        time += 30 * 60_000 - 1
        assertFalse(model.checkExpired())
        time += 1
        assertTrue(model.checkExpired())
        assertTrue(model.state.value.expired)
        // 重新生成后又有效
        model.create()
        model.submission.idle()
        assertFalse(model.state.value.expired || model.checkExpired())
        model.revoke()
        assertEquals(SpaceInviteViewModel.REVOKE, model.submission.completed.first { it == SpaceInviteViewModel.REVOKE })
        assertEquals(1, count("DELETE /mobile/space/11/invitations/9"))
        assertNull(model.state.value.invitation)
        assertFalse(model.checkExpired())
    }
}
