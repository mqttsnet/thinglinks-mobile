package com.mqttsnet.thinglinks.feature.space

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put

/** 刚生成的空间邀请。[token] 只能使用一次，也只在这时返回；[expireTime] 是服务端时间，格式 `yyyy-MM-dd HH:mm:ss` */
@Serializable
public data class SpaceInvitation(val id: String, val scene: String, val tenantId: String, val token: String, val expireTime: String) {
    /** 二维码的内容，由 [SpaceInvitationCode.parse] 解析 */
    val qrContent: String get() = buildJsonObject {
        put("scene", scene)
        put("tenantId", tenantId)
        put("token", token)
    }.toString()

    /** 避免邀请码随日志输出 */
    override fun toString(): String = "SpaceInvitation(id=$id, expireTime=$expireTime)"
}

/** 还能使用的邀请，用来查看和撤销 */
@Serializable
public data class SpaceInvitationRecord(
    val id: String,
    val inviterNickName: String? = null,
    val createdTime: String? = null,
    val expireTime: String,
    @SerialName("memberType") private val memberType: Int? = null,
) {
    /** 加入后的角色 */
    val role: SpaceRole get() = SpaceRole.of(memberType)
}

/** 接受邀请前给用户确认的内容 */
@Serializable
public data class SpaceInvitationPreview(
    val spaceName: String,
    val inviterNickName: String? = null,
    val expireTime: String,
    @SerialName("memberType") private val memberType: Int? = null,
) {
    /** 加入后的角色 */
    val role: SpaceRole get() = SpaceRole.of(memberType)
}

/** 从邀请二维码里读出的内容。规则由 contracts/cases/invitation-codes.json 约束 */
public data class SpaceInvitationCode(val tenantId: String, val token: String) {
    /** 避免邀请码随日志输出 */
    override fun toString(): String = "SpaceInvitationCode(tenantId=$tenantId)"

    public companion object {
        private const val SCENE = "spaceInvitation"

        /** 不是空间邀请时返回 null */
        public fun parse(text: String): SpaceInvitationCode? {
            val content = runCatching { Json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null
            fun field(name: String) = (content[name] as? JsonPrimitive)?.contentOrNull?.trim()?.ifEmpty { null }
            if (field("scene") != SCENE) return null
            return SpaceInvitationCode(field("tenantId") ?: return null, field("token") ?: return null)
        }
    }
}
