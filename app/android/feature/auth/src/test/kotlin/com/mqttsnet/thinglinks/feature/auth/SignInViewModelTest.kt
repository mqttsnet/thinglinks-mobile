package com.mqttsnet.thinglinks.feature.auth

import com.mqttsnet.thinglinks.testing.ServerTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SignInViewModelTest : ServerTest() {
    @Test
    fun signIn() = test {
        val client = client(session = null)
        val model = SignInViewModel(client)
        model.setMobile("138")
        model.sendCode()
        assertTrue(model.state.value.mobileInvalid)
        assertTrue(calls.isEmpty())
        model.setMobile("13800000000")
        model.sendCode()
        model.sendCode()
        model.submission.idle()
        assertEquals(1, calls.size, "连点只发一次")
        assertTrue(model.state.value.verifying && model.state.value.countdown > 55)
        // 返回再进来，不重复发送
        model.changeMobile()
        model.sendCode()
        assertTrue(model.state.value.verifying)
        assertEquals(1, calls.size)
        // 验证码错误：清空、显示服务端提示、不弹短提示
        replies["POST /oauth/anyTenant/login"] = failure(-9, "验证码不正确")
        model.setCode("12345")
        assertEquals(1, calls.size)
        model.setCode("123456")
        model.submission.idle()
        assertEquals("" to "验证码不正确", model.state.value.code to model.state.value.codeError)
        assertEquals("13800000000", model.state.value.mobile)
        assertNull(withTimeoutOrNull(100) { model.submission.errors.first() })
        // 其他错误：保留输入，弹提示
        replies["POST /oauth/anyTenant/login"] = 502 to "<html>"
        model.setCode("123456")
        assertEquals("UNAVAILABLE", model.submission.errors.first())
        assertEquals("123456", model.state.value.code)
        replies["POST /oauth/anyTenant/login"] = ok("""{"token":"n","refreshToken":"r2","tenantId":null}""")
        model.submission.idle()
        model.signIn()
        model.submission.idle()
        assertNotNull(client.session.value)
        assertNull(client.session.value?.tenantId)
    }
}
