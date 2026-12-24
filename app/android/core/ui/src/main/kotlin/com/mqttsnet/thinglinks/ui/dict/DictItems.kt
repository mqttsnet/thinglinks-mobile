package com.mqttsnet.thinglinks.ui.dict

import com.mqttsnet.thinglinks.designsystem.component.TLTagTone
import com.mqttsnet.thinglinks.feature.dict.DictItem
import com.mqttsnet.thinglinks.feature.dict.DictTone

/** 选择时能用的选项：启用的，加上现在的值。它停用或者被删掉了也要列出来，否则看不出现在是什么；换成别的以后就选不回来了 */
internal fun List<DictItem>.choices(selected: String?): List<DictItem> {
    val listed = filter { it.enabled || it.key == selected }
    return if (selected == null || listed.any { it.key == selected }) listed else listed + DictItem(selected, state = false)
}

internal val DictTone.tag: TLTagTone
    get() = when (this) {
        DictTone.NORMAL -> TLTagTone.Neutral
        DictTone.BRAND -> TLTagTone.Brand
        DictTone.OK -> TLTagTone.Ok
        DictTone.WARN -> TLTagTone.Warn
        DictTone.DANGER -> TLTagTone.Danger
    }
