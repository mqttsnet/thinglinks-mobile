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
import com.mqttsnet.thinglinks.feature.space.BindableDevice
import com.mqttsnet.thinglinks.feature.space.BindableDevices
import com.mqttsnet.thinglinks.feature.space.SpaceDetail
import com.mqttsnet.thinglinks.feature.space.SpaceDevice
import com.mqttsnet.thinglinks.feature.space.SpaceInvitation
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationPreview
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationRecord
import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.feature.space.SpaceRoom
import com.mqttsnet.thinglinks.feature.space.SpaceSummary
import com.mqttsnet.thinglinks.feature.space.spaceError
import com.mqttsnet.thinglinks.feature.tenant.JoinableTenant
import com.mqttsnet.thinglinks.feature.tenant.Tenant
import com.mqttsnet.thinglinks.feature.tenant.TenantEntry
import com.mqttsnet.thinglinks.feature.tenant.tenantEntry
import com.mqttsnet.thinglinks.feature.user.User
import com.mqttsnet.thinglinks.generated.AppResource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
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
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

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
        override fun save(session: Session?) {
            this.session = session
        }
    }

    @Test
    fun endpoints() {
        val failures = contractCases<Case>("endpoints.json").mapNotNull { case -> runCatching { verify(case) }.exceptionOrNull()?.let { "${case.call}: $it" } }
        assertEquals(emptyList(), failures)
    }

    private fun verify(case: Case) = runTest {
        val sent = mutableListOf<List<Any?>>()
        val store = MemoryStore(signedIn)
        val http = HttpClient(
            MockEngine { request ->
                val body = request.body.toByteArray().decodeToString().ifEmpty { null }?.let(Json::parseToJsonElement)
                sent += listOf(request.method.value, request.url.encodedPath, request.url.parameters.entries().associate { it.key to it.value.single() }, body)
                respond("""{"code":0,"data":${case.data}}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
            },
        ) { configure() }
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
            "access.resources" -> access.resources()
            "access.routers" -> access.routers()
            "dicts.load" -> dicts.load(args[0].jsonArray.map { it.jsonPrimitive.content }).mapValues { (_, items) -> items.map { mapOf("key" to it.key, "name" to it.text("zh-CN")) } }
            "parameters.load" -> parameters.load(args[0].jsonArray.map { it.jsonPrimitive.content })
            "auth.sendCode" -> auth.sendCode(required(0))
            "auth.signIn" -> auth.signIn(required(0), required(1))
            "auth.signOut" -> auth.signOut()
            "tenants.mine" -> tenants.mine()
            "tenants.joinable" -> tenants.joinable(text(0))
            "tenants.enter" -> tenants.enter(required(0))
            "tenants.entryTo" -> tenants.entryTo(required(0))
            "tenants.setDefault" -> tenants.setDefault(required(0))
            "users.me" -> users.me()
            "spaces.mine" -> spaces.mine()
            "spaces.detail" -> spaces.detail(required(0))
            "spaces.create" -> spaces.create(required(0), text(1), text(2))
            "spaces.update" -> spaces.update(required(0), required(1), text(2), text(3))
            "spaces.delete" -> spaces.delete(required(0))
            "spaces.leave" -> spaces.leave(required(0))
            "spaces.setAdmin" -> spaces.setAdmin(required(0), required(1), args[2].jsonPrimitive.boolean)
            "spaces.removeMember" -> spaces.removeMember(required(0), required(1))
            "spaces.transfer" -> spaces.transfer(required(0), required(1))
            "spaces.createRoom" -> spaces.createRoom(required(0), required(1))
            "spaces.renameRoom" -> spaces.renameRoom(required(0), required(1), required(2))
            "spaces.moveRoom" -> spaces.moveRoom(required(0), required(1), args[2].jsonPrimitive.int)
            "spaces.deleteRoom" -> spaces.deleteRoom(required(0), required(1))
            "spaces.bindableDevices" -> spaces.bindableDevices(required(0), text(1), args[2].jsonPrimitive.int)
            "spaces.bindDevice" -> spaces.bindDevice(required(0), required(1))
            "spaces.unbindDevice" -> spaces.unbindDevice(required(0), required(1))
            "spaces.updateDevice" -> spaces.updateDevice(required(0), required(1), text(2), text(3))
            "spaces.childDevices" -> spaces.childDevices(required(0), required(1))
            "spaces.favorites" -> spaces.favorites(required(0))
            "spaces.saveFavorites" -> spaces.saveFavorites(required(0), args[1].jsonArray.map { it.jsonPrimitive.content })
            "spaces.invitations" -> spaces.invitations(required(0))
            "spaces.revokeInvitation" -> spaces.revokeInvitation(required(0), required(1))
            "spaces.previewInvitation" -> spaces.previewInvitation(required(0))
            "spaces.invite" -> spaces.invite(required(0), args[1].jsonPrimitive.boolean, args[2].jsonPrimitive.int)
            "spaces.acceptInvitation" -> spaces.acceptInvitation(required(0))
            else -> error("没有对应的方法：$name")
        }
        return result.toJson()
    }

    private fun Any?.toJson(): JsonElement = when (this) {
        is List<*> -> JsonArray(map { it.toJson() })
        is Map<*, *> -> JsonObject(entries.associate { it.key.toString() to it.value.toJson() })
        is String -> JsonPrimitive(this)
        is Number -> JsonPrimitive(this)
        is Boolean -> JsonPrimitive(this)
        is Tenant -> fields("id" to id, "name" to name)
        is JoinableTenant -> fields("id" to id, "name" to name)
        is TenantEntry -> fields("id" to id, "step" to step.name.lowercase(), "name" to name)
        is User -> fields("id" to id, "nickName" to nickName, "mobile" to mobile)
        is SpaceSummary -> fields("id" to id, "spaceName" to spaceName, "memberCount" to memberCount, "deviceCount" to deviceCount)
        is SpaceDetail -> fields("id" to id, "rooms" to rooms, "devices" to devices)
        is SpaceRoom -> fields("id" to id, "roomName" to roomName)
        is SpaceDevice -> fields("deviceIdentification" to deviceIdentification, "deviceAlias" to deviceAlias, "roomId" to roomId, "followsGateway" to followsGateway)
        is BindableDevices -> fields("devices" to devices, "hasMore" to hasMore)
        is BindableDevice -> fields("deviceIdentification" to deviceIdentification, "deviceName" to deviceName)
        is SpaceInvitation -> fields("id" to id, "scene" to scene, "tenantId" to tenantId, "token" to token, "expireTime" to expireTime)
        is SpaceInvitationRecord -> fields("id" to id, "inviterNickName" to inviterNickName, "createdTime" to createdTime, "expireTime" to expireTime)
        is SpaceInvitationPreview -> fields("spaceName" to spaceName, "inviterNickName" to inviterNickName, "expireTime" to expireTime)
        else -> JsonNull
    }

    private fun fields(vararg entries: Pair<String, Any?>) = JsonObject(entries.associate { (key, value) -> key to value.toJson() })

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

    @Serializable
    private data class CodeFields(val tenantId: String, val token: String)

    @Serializable
    private data class InvitationCodeCase(val name: String, val text: String, val code: CodeFields?)

    @Test
    fun invitationCodes() {
        contractCases<InvitationCodeCase>("invitation-codes.json").forEach { case ->
            assertEquals(case.code, SpaceInvitationCode.parse(case.text)?.let { CodeFields(it.tenantId, it.token) }, case.name)
        }
        val invitation = SpaceInvitation("31", "spaceInvitation", "7", "t-1", "")
        assertEquals(SpaceInvitationCode("7", "t-1"), SpaceInvitationCode.parse(invitation.qrContent))
    }

    @Serializable
    private data class EntryCase(
        val name: String,
        val id: String,
        val current: String?,
        val mine: List<Tenant>,
        val joinable: List<JoinableTenant>,
        val step: String,
        val tenantName: String?,
    )

    @Test
    fun tenantEntries() = contractCases<EntryCase>("tenant-entry.json").forEach {
        val entry = tenantEntry(it.id, it.current, it.mine, it.joinable)
        assertEquals(it.step to it.tenantName, entry.step.name.lowercase() to entry.name, it.name)
    }

    private fun String.dashed() = lowercase().replace('_', '-')

    private companion object {
        val signedIn = Session("old", "refresh-1", "7")
    }
}
