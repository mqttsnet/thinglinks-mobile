package com.mqttsnet.thinglinks.app

import androidx.compose.runtime.CompositionLocalProvider
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.open.OpenStep
import com.mqttsnet.thinglinks.feature.open.OpenTarget
import com.mqttsnet.thinglinks.feature.tenant.TenantStep
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.testing.runComposition
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LocalUnsavedChanges
import com.mqttsnet.thinglinks.ui.TrackUnsaved
import com.mqttsnet.thinglinks.ui.access
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

/** 空间邀请：不在当前企业时，先让用户确认 */
class OpenInvitationTest : OpenFlowTest() {
    @Test
    fun invitationOfThisTenant() = test {
        val client = client()
        val opener = root(client).opener
        client.pending.offer(invitation("1"))
        assertEquals("t-1", opener.invitation.first { it != null }?.token)
        assertNull(client.pending.current.value)
        assertEquals("t-1", opener.takeInvitation()?.token)
        assertNull(opener.takeInvitation(), "只能取一次")
        assertEquals(0, count("GET /oauth/anyone/findCompanyDept"), "就是当前企业，不用再查")
    }

    @Test
    fun invitationSwitchesTenant() = test {
        val client = client()
        val opener = root(client).opener
        client.access.state.first { it.access.has(AppResource.HOME) }
        client.pending.offer(invitation())
        val prompt = opener.tenant()
        val entry = prompt.entry.value()
        assertEquals(TenantStep.SWITCH to "示例园区", entry.step to entry.name)
        assertEquals("1", client.session.value?.tenantId, "用户同意之前不切换")
        // 切换失败：提示原因，留在本页可以再试
        replies["PUT /oauth/anyone/switchTenantAndOrg"] = failure(400, "企业已停用")
        prompt.enter(entry)
        assertEquals("企业已停用", prompt.submission.errors.first())
        prompt.submission.idle()
        assertSame(prompt, opener.prompt.value)
        replies["PUT /oauth/anyone/switchTenantAndOrg"] = switched
        prompt.entry.settled()
        prompt.enter(entry)
        client.session.first { it?.tenantId == "8" }
        opener.prompt.first { it == null }
        assertEquals("t-1", withTimeout(3000) { opener.invitation.first { it != null } }?.token, "新企业的权限加载后接着打开")
        opener.quiet()
    }

    @Test
    fun invitationJoinsTenant() = test {
        mine()
        replies["GET /system/anyone/joinableTenants"] = ok("[]")
        val client = client(Session("t", "r"))
        val opener = root(client).opener
        client.pending.offer(invitation())
        val prompt = opener.tenant()
        assertEquals(TenantStep.JOIN to null, prompt.entry.value().let { it.step to it.name })
        replies["POST /base/anyone/joinTenant"] = failure(400, "这家企业没有开放自助加入")
        prompt.enter(prompt.entry.value())
        assertEquals("这家企业没有开放自助加入", prompt.submission.errors.first())
        // 加入成功但切换失败：再看一次，下次只要切换
        prompt.submission.idle()
        replies["POST /base/anyone/joinTenant"] = ok("true")
        replies["PUT /oauth/anyone/switchTenantAndOrg"] = failure(500, "系统繁忙")
        mine(there)
        prompt.enter(prompt.entry.value())
        prompt.entry.state.first { (it as? LoadState.Loaded)?.value?.step == TenantStep.SWITCH }
        replies["PUT /oauth/anyone/switchTenantAndOrg"] = switched
        prompt.submission.idle()
        prompt.enter(prompt.entry.value())
        assertNotNull(withTimeout(3000) { opener.invitation.first { it != null } })
        assertEquals(2, count("POST /base/anyone/joinTenant"))
    }

    @Test
    fun cancelInvitation() = test {
        val client = client()
        val opener = root(client).opener
        client.pending.offer(invitation())
        val prompt = opener.tenant()
        val entry = prompt.entry.value()
        handlers["PUT /oauth/anyone/switchTenantAndOrg"] = { _, _ ->
            Thread.sleep(300)
            switched
        }
        prompt.enter(entry)
        delay(100)
        opener.cancel()
        opener.prompt.first { it == null }
        assertEquals("1", client.session.value?.tenantId)
        client.session.first { it?.tenantId == "8" }
        client.access.state.first { it is AccessState.Ready }
        delay(100)
        assertNull(client.pending.current.value)
        assertNull(opener.invitation.value, "已经发出的切换不能撤回，但不再打开邀请")
        opener.quiet()
    }

    @Test
    fun disabledOrOffline() = test {
        mine(here, """{"id":"8","name":"示例园区","state":false}""")
        val client = client()
        val opener = root(client).opener
        client.pending.offer(invitation())
        assertEquals(TenantStep.DISABLED, opener.tenant().entry.value().step)
        // 查询失败可以重试
        opener.cancel()
        opener.prompt.first { it == null }
        replies["GET /oauth/anyone/findCompanyDept"] = failure(500, "系统繁忙")
        client.pending.offer(invitation())
        val retry = opener.tenant()
        assertIs<LoadState.Failed>(retry.entry.settled())
        mine(here, there)
        retry.entry.load()
        retry.entry.state.first { it is LoadState.Loaded }
    }

    @Test
    fun signOutDropsInvitation() = test {
        val client = client()
        val opener = root(client).opener
        client.pending.offer(invitation())
        opener.tenant()
        client.auth.signOut()
        opener.prompt.first { it == null }
        assertNull(client.pending.current.value)
        opener.quiet()
    }

    @Test
    fun unsavedChanges() = test {
        val client = client()
        val root = root(client)
        val opener = root.opener
        runComposition({ CompositionLocalProvider(LocalUnsavedChanges provides root.unsaved) { TrackUnsaved(changed = true) } }) {
            client.pending.offer(invitation())
            assertIs<OpenPrompt.Discard>(opener.prompt.first { it != null })
            assertEquals(0, count("GET /oauth/anyone/findCompanyDept"))
            opener.cancel()
            opener.prompt.first { it == null }
            assertNull(client.pending.current.value, "不离开就不打开")
            client.pending.offer(invitation())
            assertIs<OpenPrompt.Discard>(opener.prompt.first { it != null }).leave()
            opener.prompt.first { it is OpenPrompt.Tenant }
            // 不换企业时，原来的页面还在，不用问
            client.pending.offer(invitation("1"))
            assertNotNull(withTimeout(3000) { opener.invitation.first { it != null } })
        }
    }

    @Test
    fun deviceClaim() = test {
        // 权限加载不出来也一样，只要登录了就说明
        replies["GET /mobile/anyone/bootstrap"] = failure(500, "系统繁忙")
        val client = client()
        val opener = root(client).opener
        listOf("1", "8").forEach {
            client.pending.offer(OpenTarget.DeviceClaim(it, "ABCD23456789"))
            assertEquals(OpenNotice.DeviceClaimSoon, opener.notice())
            assertNull(client.pending.current.value)
        }
        assertEquals("1", client.session.value?.tenantId, "还不支持，不切换企业")
        assertNull(opener.prompt.value)
        val guest = client(session = null)
        val waiting = root(guest).opener
        guest.pending.offer(OpenTarget.DeviceClaim("8", "ABCD23456789"))
        waiting.quiet()
        assertEquals(OpenStep.SIGN_IN, guest.pending.current.value?.step, "登录后再说明")
    }
}
