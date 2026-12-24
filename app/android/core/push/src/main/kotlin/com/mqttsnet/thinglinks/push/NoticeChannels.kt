package com.mqttsnet.thinglinks.push

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.mqttsnet.thinglinks.feature.open.NotificationType
import com.mqttsnet.thinglinks.strings.R

/** 通知渠道，用户可以在系统设置里分别调整。启用推送时才建，否则设置里会出现用不上的渠道 */
internal fun createNoticeChannels(context: Context) = context.getSystemService(NotificationManager::class.java).createNotificationChannels(
    NotificationType.entries.map { NotificationChannel(it.code, context.getString(it.label), it.importance) },
)

private val NotificationType.label
    get() = when (this) {
        NotificationType.ALARM_URGENT -> R.string.push_channel_alarm_urgent
        NotificationType.ALARM -> R.string.push_channel_alarm
        NotificationType.TODO -> R.string.push_channel_todo
        NotificationType.MESSAGE -> R.string.push_channel_message
    }

/** 渠道建好以后，应用只能调低，不能调高 */
private val NotificationType.importance
    get() = when (this) {
        NotificationType.ALARM_URGENT -> NotificationManager.IMPORTANCE_HIGH
        NotificationType.ALARM, NotificationType.TODO, NotificationType.MESSAGE -> NotificationManager.IMPORTANCE_DEFAULT
    }
