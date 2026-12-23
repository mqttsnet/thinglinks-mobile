package com.mqttsnet.thinglinks.contract

import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.auth.authError
import com.mqttsnet.thinglinks.feature.space.SpaceInvitation
import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.feature.space.SpaceSummary
import com.mqttsnet.thinglinks.feature.space.spaceError
import com.mqttsnet.thinglinks.feature.tenant.JoinableTenant
import com.mqttsnet.thinglinks.feature.tenant.Tenant
import com.mqttsnet.thinglinks.feature.user.User
import com.mqttsnet.thinglinks.generated.AppResource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive

/** 与小程序共用 contracts/cases 里的接口和空间角色用例 */
class EndpointContractTest {
    @Serializable
    private data class Case(
        val call: String,
        val args: JsonArray,
        val method: String,
        val path: String,
        val query: Map<String, String> = emptyMap(),
        val body: JsonElement? = null,
        val data: JsonElement,
        val result: JsonElement? = null,
        val sessionAfter: Session? = signedIn,
    )

    /** @property resources 资源编码列表，`"all"` 表示全部 */
    @Serializable
    private data class AccessCase(val name: String, val memberType: Int?, val role: String, val resources: JsonElement, val permissions: Map<String, String>)

    private class MemoryStore(var session: Session?) : SessionStore {
        override fun load() = session
        override fun save(session: Session?) { this.session = session }
    }

    @Test
    fun endpoints() {
        val failures = contractCases<Case>("endpoints.json").mapNotNull { case -> runCatching { verify(case) }.exceptionOrNull()?.let { "${case.call}: $it" } }
        assertEquals(emptyList(), failures)
    }

    private fun verify(case: Case) = runTest {
        val sent = mutableListOf<List<Any?>>()
        val store = MemoryStore(signedIn)
        val http = HttpClient(MockEngine { request ->
            val body = request.body.toByteArray().decodeToString().ifEmpty { null }?.let(Json::parseToJsonElement)
            sent += listOf(request.method.value, request.url.encodedPath, request.url.parameters.entries().associate { it.key to it.value.single() }, body)
            respond("""{"code":0,"data":${case.data}}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }) { configure() }
        // 用真实时间：虚拟时间会立刻跳过退出登录的等待上限，请求还没发出就结束了
        val result = withContext(Dispatchers.Default) { ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, http)).call(case.call, case.args) }
        assertEquals(listOf(listOf(case.method, case.path, case.query, case.body)), sent)
        assertEquals(case.sessionAfter, store.session)
        if (case.result != null) assertEquals(case.result, result)
    }

    private suspend fun ThingLinks.call(name: String, args: JsonArray): JsonElement {
        fun text(index: Int) = args[index].jsonPrimitive.contentOrNull
        fun required(index: Int) = args[index].jsonPrimitive.content
        val result: Any? = when (name) {
            "access.load" -> access.load()
            "auth.sendCode" -> auth.sendCode(required(0))
            "auth.signIn" -> auth.signIn(required(0), required(1))
            "auth.signOut" -> auth.signOut()
            "tenants.mine" -> tenants.mine()
            "tenants.joinable" -> tenants.joinable(text(0))
            "tenants.enter" -> tenants.enter(required(0))
            "tenants.setDefault" -> tenants.setDefault(required(0))
            "users.me" -> users.me()
            "spaces.mine" -> spaces.mine()
            "spaces.create" -> spaces.create(required(0), text(1), text(2))
            "spaces.update" -> spaces.update(required(0), required(1), text(2), text(3))
            "spaces.delete" -> spaces.delete(required(0))
            "spaces.leave" -> spaces.leave(required(0))
            "spaces.setAdmin" -> spaces.setAdmin(required(0), required(1), args[2].jsonPrimitive.boolean)
            "spaces.removeMember" -> spaces.removeMember(required(0), required(1))
            "spaces.invite" -> spaces.invite(required(0), args[1].jsonPrimitive.boolean, args[2].jsonPrimitive.int)
            "spaces.acceptInvitation" -> spaces.acceptInvitation(required(0))
            else -> error("没有对应的方法：$name")
        }
        return result.toJson()
    }

    private fun Any?.toJson(): JsonElement = when (this) {
        is List<*> -> JsonArray(map { it.toJson() })
        is String -> JsonPrimitive(this)
        is Tenant -> fields("id" to id, "name" to name)
        is JoinableTenant -> fields("id" to id, "name" to name)
        is User -> fields("id" to id, "nickName" to nickName, "mobile" to mobile)
        is SpaceSummary -> fields("id" to id, "spaceName" to spaceName, "memberCount" to memberCount, "deviceCount" to deviceCount)
        is SpaceInvitation -> fields("scene" to scene, "token" to token, "expireTime" to expireTime)
        else -> JsonNull
    }

    private fun fields(vararg entries: Pair<String, Any?>) = JsonObject(
        entries.associate { (key, value) -> key to if (value is Number) JsonPrimitive(value) else JsonPrimitive(value?.toString()) },
    )

    @Test
    fun spaceAccess() = contractCases<AccessCase>("space-access.json").forEach { case ->
        val role = SpaceRole.of(case.memberType)
        val codes = (case.resources as? JsonArray)?.map { it.jsonPrimitive.content } ?: AppResource.entries.map { it.code }
        val access = Access(codes.toSet())
        assertEquals(case.role, role.name.lowercase(), case.name)
        assertEquals(case.permissions, SpaceAction.entries.associate { it.name.dashed() to access.check(it, role).name.dashed() }, case.name)
        assertEquals(codes.isEmpty(), access.isEmpty, case.name)
    }

    @Serializable
    private data class MemberCase(
        val name: String,
        val mine: Int,
        val target: Int,
        @SerialName("assign-admin") val assignAdmin: String,
        @SerialName("manage-members") val manageMembers: String,
    )

    @Test
    fun memberAccess() = contractCases<MemberCase>("member-access.json").forEach { case ->
        val access = Access(AppResource.entries.map { it.code }.toSet())
        fun check(action: SpaceAction) = access.checkMember(action, SpaceRole.of(case.mine), SpaceRole.of(case.target)).name.dashed()
        assertEquals(case.assignAdmin, check(SpaceAction.ASSIGN_ADMIN), case.name)
        assertEquals(case.manageMembers, check(SpaceAction.MANAGE_MEMBERS), case.name)
    }

    @Serializable
    private data class ErrorCase(val name: String, val code: Int?, val error: String?)

    @Test
    fun spaceErrors() = contractCases<ErrorCase>("space-errors.json").forEach {
        assertEquals(it.error, ApiException(ApiErrorKind.BUSINESS, "", it.code).spaceError?.name?.lowercase(), it.name)
    }

    @Test
    fun authErrors() = contractCases<ErrorCase>("auth-errors.json").forEach {
        assertEquals(it.error, ApiException(ApiErrorKind.BUSINESS, "", it.code).authError?.name?.dashed(), it.name)
    }

    private fun String.dashed() = lowercase().replace('_', '-')

    private companion object {
        val signedIn = Session("old", "refresh-1", "7")
    }
}
