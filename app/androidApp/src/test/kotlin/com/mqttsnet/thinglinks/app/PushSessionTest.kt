package com.mqttsnet.thinglinks.app

import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.push.PushBackend
import com.mqttsnet.thinglinks.feature.push.PushBinding
import com.mqttsnet.thinglinks.feature.push.PushListener
import com.mqttsnet.thinglinks.feature.push.PushProvider
import com.mqttsnet.thinglinks.feature.push.PushServices
import com.mqttsnet.thinglinks.feature.push.PushState
import com.mqttsnet.thinglinks.feature.push.PushStore
import kotlinx.coroutines.delay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 推送跟着登录态走 */
class PushSessionTest : OpenFlowTest() {
    /** 手机、推送通道和平台都在这一个对象里，[events] 按顺序记下发生了什么 */
    private class Phone : PushProvider, PushBackend, PushStore {
        val events = mutableListOf<String>()
        val saved = mutableMapOf<String, String>()
        var offline = false
        var listener: PushListener? = null
        override val channel = "fake"

        override fun start(listener: PushListener) {
            events += "start"
            this.listener = listener
            listener.onToken("t1")
        }

        override fun stop() {
            events += "stop"
            listener = null
        }

        override fun remove(notificationId: String) = Unit

        override fun clear() {
            events += "clear"
        }

        override suspend fun bind(installationId: String, channel: String, token: String): PushBinding {
            events += "bind $token"
            return PushBinding("b", "c")
        }

        override suspend fun unbind(installationId: String, credential: String) {
            if (offline) throw ApiException(ApiErrorKind.OFFLINE, "断网")
            events += "unbind $credential"
        }

        override fun load(name: String) = saved[name]

        override fun save(name: String, value: String?) {
            if (value == null) saved -= name else saved[name] = value
        }
    }

    /** 登录后登记，退出后停下，换企业不重新登记，联网后补上没做完的解绑 */
    @Test
    fun pushFollowsSession() = test {
        val phone = Phone()
        val client = client(session = null, push = PushServices(phone, phone, phone))
        root(client)
        delay(50)
        assertEquals(emptyList(), phone.events, "登录之前不申请")
        replies["POST /oauth/anyTenant/login"] = ok("""{"token":"a","refreshToken":"b","tenantId":"1"}""")
        client.auth.signIn("13800000000", "123456")
        until("登记") { client.push.state.value == PushState.REGISTERED }
        client.tenants.enter("8")
        delay(80)
        assertEquals(listOf("start", "bind t1"), phone.events, "换企业不用重新登记")
        phone.listener!!.onToken("t2")
        until("换标识") { "bind t2" in phone.events }
        // 断网时退出：先停下，联网后再解绑
        phone.offline = true
        replies["POST /oauth/anyUser/logout"] = 502 to "<html>"
        client.auth.signOut()
        until("停下") { "stop" in phone.events && client.session.value == null }
        assertEquals("c", phone.saved["pending-unbind"])
        network.online.value = false
        delay(20)
        phone.offline = false
        network.online.value = true
        until("补上解绑") { "unbind c" in phone.events }
        assertNull(phone.saved["pending-unbind"])
        // 再登录要重新登记
        client.auth.signIn("13800000000", "123456")
        until("重新登记") { phone.events.count { it == "start" } == 2 && client.push.state.value == PushState.REGISTERED }
    }

    @Test
    fun withoutPush() = test {
        val client = client()
        root(client)
        delay(80)
        assertEquals(PushState.NOT_BUILT, client.push.state.value)
        client.auth.signOut()
        assertNull(client.session.value)
    }
}
