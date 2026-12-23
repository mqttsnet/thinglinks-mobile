package com.mqttsnet.thinglinks.feature.open

/** 只表示怎么提醒，打开哪个页面由平台返回。[code] 也是安卓通知渠道和 iOS 通知类别的编号，不能改 */
public enum class NotificationType(public val code: String) {
    ALARM_URGENT("alarm_urgent"),
    ALARM("alarm"),
    TODO("todo"),
    MESSAGE("message"),
}

/**
 * 推送里带的内容，只有编号，没有正文、网址和要执行的动作。
 *
 * @property bindingId 推送发给哪次登录。只用来决定 App 打开着时要不要弹提示，
 * 不能用来判断通知是谁的：同一个人重新登录后它也会变
 */
public data class NotificationTarget(val id: String, val tenantId: String, val bindingId: String, val type: NotificationType) {
    /** 避免绑定号随日志输出 */
    override fun toString(): String = "NotificationTarget(id=$id, tenantId=$tenantId, type=$type)"

    public companion object {
        private const val VERSION = "1"

        /** 版本或类型不认识、缺少编号时返回 null，这时打开消息列表 */
        public fun of(fields: Map<String, String>): NotificationTarget? {
            if (fields["v"] != VERSION) return null
            fun field(name: String) = fields[name]?.trim()?.ifEmpty { null }
            val type = NotificationType.entries.find { it.code == field("type") } ?: return null
            return NotificationTarget(field("id") ?: return null, field("tenantId") ?: return null, field("bindingId").orEmpty(), type)
        }
    }
}
