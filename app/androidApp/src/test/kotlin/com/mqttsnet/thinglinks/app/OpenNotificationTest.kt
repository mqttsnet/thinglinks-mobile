package com.mqttsnet.thinglinks.app

import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.open.OpenStep
import com.mqttsnet.thinglinks.feature.open.OpenTarget
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** 通知：平台确认是本人的才打开，不用用户确认切换企业 */
class OpenNotificationTest : OpenFlowTest() {
    @Test
    fun notificationSwitchesTenant() = test {
        val confirmer = Confirmer()
        val client = client(notifications = confirmer)
        val opener = root(client).opener
        links.receive(notice())
        assertEquals(OpenNotice.TenantSwitched("示例园区"), opener.notice())
        assertEquals("8", client.session.value?.tenantId)
        assertEquals(OpenNotice.MessagesSoon, opener.notice(), "新企业的权限加载后打开")
        assertEquals(1, confirmer.asked)
        assertNull(client.pending.current.value)
        assertNull(links.unfinished)
        assertNull(opener.prompt.value, "通知不用用户确认切换")
    }

    @Test
    fun notificationNotMineOrUnsupported() = test {
        val client = client(notifications = Confirmer { false })
        val opener = root(client).opener
        links.receive(notice())
        assertEquals(OpenNotice.NotMine, opener.notice())
        val failing = client(notifications = Confirmer { throw ApiException(ApiErrorKind.OFFLINE, "断网") })
        val second = root(failing).opener
        links.receive(notice("92"))
        failing.pending.offer(OpenTarget.parse(notice("93"))!!)
        assertEquals(OpenNotice.Failed("断网"), second.notice())
        val none = client()
        val third = root(none).opener
        none.pending.offer(OpenTarget.parse(notice("94"))!!)
        assertEquals(OpenNotice.MessagesSoon, third.notice())
        listOf(client, failing, none).forEach {
            assertEquals("1", it.session.value?.tenantId, "不切换企业")
            it.step(null)
        }
        assertEquals(0, count("GET /oauth/anyone/findCompanyDept"))
    }

    @Test
    fun notificationOfLostTenant() = test {
        mine(here)
        replies["GET /system/anyone/joinableTenants"] = ok("[$there]")
        val client = client(notifications = Confirmer())
        val opener = root(client).opener
        links.receive(notice())
        assertEquals(OpenNotice.TenantLeft, opener.notice(), "通知不能让用户加入企业")
        mine(here, """{"id":"8","name":"示例园区","employeeState":false}""")
        links.receive(notice())
        assertEquals(OpenNotice.TenantDisabled("示例园区"), opener.notice())
        client.step(null)
        assertEquals(0, count("POST /base/anyone/joinTenant"))
    }

    @Test
    fun signInFirst() = test {
        val confirmer = Confirmer()
        val client = client(session = null, notifications = confirmer)
        val opener = root(client).opener
        links.receive(notice())
        client.step(OpenStep.SIGN_IN)
        assertEquals(0, confirmer.asked, "登录之前不确认")
        assertEquals(notice(), links.unfinished)
        replies["POST /oauth/anyTenant/login"] = ok("""{"token":"a","refreshToken":"b","tenantId":"1"}""")
        client.auth.signIn("13800000000", "123456")
        assertEquals(OpenNotice.TenantSwitched("示例园区"), opener.notice())
        assertEquals(OpenNotice.MessagesSoon, opener.notice())
        assertEquals(1, confirmer.asked)
    }

    /** 确认的结果回来时已经换成另一条，不能把新的当成确认过的 */
    @Test
    fun replacedWhileConfirming() = test {
        val gate = CompletableDeferred<Boolean>()
        var second = false
        val confirmer = Confirmer()
        confirmer.answer = { if (second) false else gate.await() }
        val client = client(notifications = confirmer)
        val opener = root(client).opener
        links.receive(notice("1"))
        until("第一条") { confirmer.asked == 1 }
        second = true
        links.receive(notice("2"))
        gate.complete(true)
        assertEquals(OpenNotice.NotMine, opener.notice())
        assertEquals("1", client.session.value?.tenantId)
    }

    @Test
    fun rebuildDoesNotRepeat() = test {
        val confirmer = Confirmer { awaitCancellation() }
        val client = client(notifications = confirmer)
        root(client)
        links.receive(notice())
        client.step(OpenStep.CONFIRM)
        val saved = assertNotNull(links.unfinished)
        // 不保留活动：ViewModel 没了，进程还在
        stores.removeAt(0).clear()
        confirmer.answer = { true }
        val opener = root(client).opener
        links.restore(saved)
        assertEquals(OpenNotice.TenantSwitched("示例园区"), opener.notice())
        assertEquals(OpenNotice.MessagesSoon, opener.notice())
        assertNull(links.unfinished)
        links.restore(saved)
        opener.quiet()
        assertNull(client.pending.current.value, "处理完再重建，不重复打开")
        // 用户再点一次同一条通知，要能打开
        links.receive(notice())
        assertEquals(OpenNotice.MessagesSoon, opener.notice())
    }

    @Test
    fun processDeath() = test {
        val client = client(session = null)
        root(client)
        links.receive(notice())
        client.step(OpenStep.SIGN_IN)
        val saved = assertNotNull(links.unfinished)
        // 新进程
        val restored = LinkInbox()
        val next = client(session = null)
        restored.restore(saved)
        val job = launch { restored.deliver(next.pending) }
        next.step(OpenStep.SIGN_IN)
        job.cancel()
        assertEquals(saved, restored.unfinished)
    }

    @Test
    fun beforeConsent() = test {
        links.receive("https://example.com")
        links.receive("""{"scene":"other"}""")
        links.receive("thinglinks://pay?id=1")
        assertNull(links.unfinished, "不认识的不留")
        links.receive(notice("1"))
        links.receive(notice("2"))
        assertEquals(notice("2"), links.unfinished)
        val client = client(notifications = Confirmer { false })
        val opener = root(client).opener
        assertEquals(OpenNotice.NotMine, opener.notice())
        opener.quiet()
    }
}
