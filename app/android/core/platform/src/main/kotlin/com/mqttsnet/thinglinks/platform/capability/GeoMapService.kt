package com.mqttsnet.thinglinks.platform.capability

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import java.util.Locale

/** 用系统的 `geo:` 链接打开手机上的地图应用，装了几个时由用户选择 */
class GeoMapService(context: Context) : MapService {
    private val context = context.applicationContext
    override val available = true

    override suspend fun open(latitude: Double, longitude: Double, name: String): CapabilityResult<Unit> {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(geoLink(latitude, longitude, name))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            CapabilityResult.Success(Unit)
        } catch (_: ActivityNotFoundException) {
            // 没有装地图应用
            CapabilityResult.Unsupported
        }
    }
}

internal fun geoLink(latitude: Double, longitude: Double, name: String): String {
    // 有的系统语言用逗号当小数点，直接拼会变成别的位置
    val point = String.format(Locale.ROOT, "%.6f,%.6f", latitude, longitude)
    // 名称写在括号里，所以里面的括号也要编码，Uri.encode 不处理括号
    return "geo:$point?q=$point(${URLEncoder.encode(name, "UTF-8").replace("+", "%20")})"
}
