package com.mqttsnet.thinglinks.feature.user

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import io.ktor.http.HttpMethod
import kotlinx.serialization.Serializable
import kotlin.coroutines.cancellation.CancellationException

@Serializable
public data class User(val id: String, val nickName: String? = null, val mobile: String? = null, val email: String? = null) {
    /** 避免手机号随日志输出 */
    override fun toString(): String = "User(id=$id)"
}

public class UserRepository internal constructor(private val api: ApiClient) {
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun me(): User = api.request(HttpMethod.Get, "/oauth/anyone/getUserInfoById", User.serializer())
}
