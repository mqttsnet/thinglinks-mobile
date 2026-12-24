package com.mqttsnet.thinglinks.ui.dict

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.dict.DictItem

/** 预览用的字典。`none` 取不到，`many` 的选项超过 4 个 */
@Composable
internal fun PreviewDicts(content: @Composable () -> Unit) {
    val dicts = remember { DictStore(::previewItems) }
    CompositionLocalProvider(LocalDicts provides dicts, content = content)
}

private fun previewItems(type: String): List<DictItem> = when (type) {
    "level" -> listOf(
        item("1", "提示", "Notice", "tag blue"),
        item("2", "一般", "Minor", "tag orange"),
        item("3", "严重", "Critical", "tag red"),
        item("0", "已废弃的等级", "Retired level", enabled = false),
    )
    "many" -> List(9) { item("$it", "第 ${it + 1} 种处理方式", "Handling option ${it + 1}") }
    else -> throw ApiException(ApiErrorKind.OFFLINE, "没有网络")
}

private fun item(key: String, chinese: String, english: String, style: String? = null, enabled: Boolean = true) =
    DictItem(key, chinese, """{"en-US":"$english"}""", style, enabled)
