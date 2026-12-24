package com.mqttsnet.thinglinks.push

import android.content.Context
import android.os.Build
import com.mqttsnet.thinglinks.feature.push.PushProvider
import java.util.ServiceLoader

/**
 * 一个推送通道。每个通道是一个 `android/push/<名称>` 模块，用 [ServiceLoader] 登记，
 * 在 `local.properties` 的 `thinglinks.push.channels` 里写了才参与编译。
 * 通知权限也由通道模块自己声明，没有通道时应用不声明。
 */
interface PushChannel {
    /** 适合哪些厂商的手机，和 [Build.MANUFACTURER] 比较，不区分大小写。为空表示不限，没有专用通道时才用 */
    val manufacturers: Set<String>

    fun provider(context: Context): PushProvider
}

/** 一台手机只启用一个通道。一个都没有编译进来，或者没有适合这台手机的，返回 null，不启用推送 */
fun selectPushProvider(context: Context): PushProvider? {
    val channel = choose(ServiceLoader.load(PushChannel::class.java, context.classLoader).toList(), Build.MANUFACTURER) ?: return null
    createNoticeChannels(context)
    return channel.provider(context)
}

internal fun choose(channels: List<PushChannel>, manufacturer: String): PushChannel? =
    channels.find { channel -> channel.manufacturers.any { it.equals(manufacturer, ignoreCase = true) } } ?: channels.find { it.manufacturers.isEmpty() }
