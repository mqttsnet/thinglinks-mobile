package com.mqttsnet.thinglinks.push

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.mqttsnet.thinglinks.feature.open.NotificationTarget
import java.net.URLEncoder

/** 通知对应的链接，由 `OpenTarget.parse` 识别 */
fun noticeLink(target: NotificationTarget): String {
    val fields = mapOf("v" to "1", "id" to target.id, "tenantId" to target.tenantId, "bindingId" to target.bindingId, "type" to target.type.code)
    return "thinglinks://notice?" + fields.map { (name, value) -> "$name=${URLEncoder.encode(value, "UTF-8")}" }.joinToString("&")
}

/** 点通知时打开应用，和点链接走同一条路。每条通知的链接不同，所以不会互相覆盖 */
fun noticeIntent(context: Context, target: NotificationTarget): PendingIntent {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(noticeLink(target))).setPackage(context.packageName)
    return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
}
