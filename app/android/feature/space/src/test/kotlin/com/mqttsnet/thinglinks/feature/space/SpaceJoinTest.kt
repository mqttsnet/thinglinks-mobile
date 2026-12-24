package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.feature.open.OpenTarget
import com.mqttsnet.thinglinks.testing.ServerTest
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.access
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** 输入邀请码或者扫码加入空间 */
class SpaceJoinTest : ServerTest() {
    private val preview = """{"spaceName":"示范园","inviterNickName":"小禾","expireTime":"2026-12-23 20:00:00","memberType":0}"""

    @Test
    fun joinByTyping() = test {
        resources("mobile:home")
        val client = client()
        client.access.load()
        val model = SpaceJoinViewModel(client, code = null)
        assertTrue(model.typed)
        assertEquals(JoinStep.Input, model.step.value())
        replies["GET /mobile/anyone/spaceInvitation"] = failure(400, "邀请已失效")
        model.setText(" t-1 ")
        model.next()
        assertEquals("邀请已失效", model.submission.errors.first())
        assertEquals(JoinStep.Input, model.step.value(), "留在输入框，可以改了再试")
        replies["GET /mobile/anyone/spaceInvitation"] = ok(preview)
        model.submission.idle()
        model.next()
        model.submission.idle()
        assertContains(calls.last(), "token=t-1")
        val step = assertIs<JoinStep.Preview>(model.step.value())
        assertEquals("示范园", step.invitation.spaceName)
        model.backToInput()
        assertEquals(" t-1 ", model.text.value)
        replies["POST /mobile/anyone/spaceInvitation/accept"] = ok("""{"spaceId":"12"}""")
        model.accept(step)
        model.submission.idle()
        assertEquals("12", model.joined.value)

        // 贴进来的是本企业的二维码内容，直接预览
        model.setText("""{"scene":"spaceInvitation","tenantId":"1","token":"t-2"}""")
        model.next()
        model.submission.idle()
        assertEquals("t-2", assertIs<JoinStep.Preview>(model.step.value()).token)
        assertNull(client.pending.current.value)
        // 其他企业的交给根页面，这里留在输入框，取消后可以接着改
        model.backToInput()
        model.setText("""{"scene":"spaceInvitation","tenantId":"8","token":"t-3"}""")
        model.next()
        model.submission.idle()
        assertEquals(OpenTarget.Invitation(SpaceInvitationCode("8", "t-3")), client.pending.current.value?.target)
        assertEquals(JoinStep.Input, model.step.value())
    }

    @Test
    fun joinByScanning() = test {
        val model = SpaceJoinViewModel(client(), SpaceInvitationCode("1", "t-1"))
        assertFalse(model.typed)
        replies["GET /mobile/anyone/spaceInvitation"] = failure(500, "系统繁忙")
        assertIs<LoadState.Failed>(model.step.settled())
        replies["GET /mobile/anyone/spaceInvitation"] = ok(preview)
        model.step.load()
        model.step.state.first { (it as? LoadState.Loaded)?.value is JoinStep.Preview }
    }

    @Test
    fun joinWithoutSpaceResource() = test {
        resources("mobile:alarm")
        val client = client()
        client.access.load()
        replies["POST /mobile/anyone/spaceInvitation/accept"] = ok("""{"spaceId":"12"}""")
        val model = SpaceJoinViewModel(client, code = null)
        model.accept(JoinStep.Preview("t-1", SpaceInvitationPreview("示范园", expireTime = "")))
        model.step.state.first { (it as? LoadState.Loaded)?.value == JoinStep.Done("示范园") }
        assertNull(model.joined.value, "没有首页和空间权限，不打开空间")
    }
}
