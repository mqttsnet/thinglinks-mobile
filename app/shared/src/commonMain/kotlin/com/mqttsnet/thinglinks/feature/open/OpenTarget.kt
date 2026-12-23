package com.mqttsnet.thinglinks.feature.open

import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode
import io.ktor.http.parseQueryString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** 扫码、点链接、点通知后要打开的目标。增加一种时，在 [parse] 登记怎么识别，各端的 `when` 会提示还没处理 */
public sealed interface OpenTarget {
    /** 目标所属的企业，要先切换过去才能打开。和企业无关时为 null */
    public val tenantId: String?

    /** 要不要先由平台确认能打开，再切换企业。不能时，用户会留在原来的企业 */
    public val confirmsFirst: Boolean

    /** 平台只能在邀请所属的企业里查邀请，所以先切换，再在预览页确认 */
    public data class Invitation(val code: SpaceInvitationCode) : OpenTarget {
        override val tenantId: String get() = code.tenantId
        override val confirmsFirst: Boolean get() = false
    }

    /** 设备上的绑定码 */
    public data class DeviceClaim(override val tenantId: String, val code: String) : OpenTarget {
        override val confirmsFirst: Boolean get() = false

        /** 避免绑定码随日志输出 */
        override fun toString(): String = "DeviceClaim(tenantId=$tenantId)"
    }

    public data class Notification(val notification: NotificationTarget) : OpenTarget {
        override val tenantId: String get() = notification.tenantId
        override val confirmsFirst: Boolean get() = true
    }

    /** 看不懂的通知，可能来自更新的版本 */
    public data object Messages : OpenTarget {
        override val tenantId: String? get() = null
        override val confirmsFirst: Boolean get() = false
    }

    public companion object {
        private const val LINK = "thinglinks://"

        /** 二维码按 `scene` 识别 */
        private val scenes: Map<String, (JsonObject) -> OpenTarget?> = mapOf(
            "spaceInvitation" to { content -> SpaceInvitationCode.parse(content.toString())?.let(::Invitation) },
            "deviceClaim" to { content -> DeviceClaim(content.text("tenantId") ?: return@to null, content.text("code") ?: return@to null) },
        )

        /** 链接按 `thinglinks://` 后面的名称识别。只接收编号，不接收网址和动作 */
        private val links: Map<String, (Map<String, String>) -> OpenTarget?> = mapOf(
            "notice" to { fields -> NotificationTarget.of(fields)?.let(::Notification) ?: Messages },
        )

        /** 不认识时返回 null。规则由 contracts/cases/open-targets.json 约束 */
        public fun parse(text: String): OpenTarget? = if (text.startsWith(LINK)) parseLink(text.removePrefix(LINK)) else parseScene(text)

        private fun parseLink(link: String): OpenTarget? {
            val handler = links[link.substringBefore('?').trimEnd('/')] ?: return null
            val fields = runCatching { parseQueryString(link.substringAfter('?', "")).entries().associate { it.key to it.value.first() } }
            return handler(fields.getOrDefault(emptyMap()))
        }

        private fun parseScene(text: String): OpenTarget? {
            val content = runCatching { Json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null
            return scenes[content.text("scene")]?.invoke(content)
        }

        private fun JsonObject.text(name: String) = (get(name) as? JsonPrimitive)?.contentOrNull?.trim()?.ifEmpty { null }
    }
}
