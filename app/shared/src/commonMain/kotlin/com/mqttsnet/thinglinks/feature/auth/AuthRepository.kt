package com.mqttsnet.thinglinks.feature.auth

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.feature.push.PushRegistration
import io.ktor.http.HttpMethod
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.coroutines.cancellation.CancellationException

/** 手机号登录。没有注册过的手机号，验证通过后由服务端自动创建账号。 */
public class AuthRepository internal constructor(private val api: ApiClient, private val push: PushRegistration) {
    /** 发送 6 位验证码，服务端限制 60 秒一次 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun sendCode(mobile: String): Unit =
        api.execute(HttpMethod.Get, "/oauth/anyTenant/sendSmsCode", query = mapOf("mobile" to mobile, "templateCode" to "MOBILE_LOGIN"), retries = false)

    /** 成功后登录态已保存。还没有企业的用户，登录态里没有企业 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun signIn(mobile: String, code: String) {
        val body = buildJsonObject {
            put("grantType", "MOBILE")
            put("mobile", mobile)
            put("code", code)
        }
        api.update(api.request(HttpMethod.Post, "/oauth/anyTenant/login", Session.serializer(), body = body))
    }

    /** 通知服务端失败也要退出，最多等 3 秒，否则断网时用户会卡在这里 */
    @Throws(CancellationException::class)
    public suspend fun signOut() {
        push.beforeSignOut()
        var notified = false
        try {
            notified = withTimeoutOrNull(3_000) { api.execute(HttpMethod.Post, "/oauth/anyUser/logout") } != null
        } catch (_: ApiException) {
        } finally {
            push.afterSignOut(unbound = notified)
            api.update(null)
        }
    }
}
