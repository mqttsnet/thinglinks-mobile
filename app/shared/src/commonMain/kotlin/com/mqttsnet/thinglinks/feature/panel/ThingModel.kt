package com.mqttsnet.thinglinks.feature.panel

import kotlinx.serialization.Serializable

/** 物模型属性，字段名与服务端一致 */
@Serializable
public data class Property(
    val propertyCode: String,
    val propertyName: String? = null,
    val datatype: String,
    val enumlist: String? = null,
    val min: String? = null,
    val max: String? = null,
    val step: String? = null,
    val unit: String? = null,
    val method: String? = null,
)

public enum class Control { READONLY, SWITCH, SELECT, SLIDER, NUMBER, TEXT }

/** 枚举取值，服务端格式为 `[ON,OFF]` */
public val Property.options: List<String>
    get() = enumlist.orEmpty().trim().removeSurrounding("[", "]").split(',').map(String::trim).filter(String::isNotEmpty)

/** 没有配置面板时，按物模型自动选择控件。规则由 contracts/cases/thing-model.json 约束。 */
public fun Property.control(): Control = when {
    method?.contains('W') != true -> Control.READONLY
    options.size == 2 -> Control.SWITCH
    options.isNotEmpty() -> Control.SELECT
    datatype == "int" || datatype == "decimal" -> if (min.isNullOrBlank() || max.isNullOrBlank()) Control.NUMBER else Control.SLIDER
    else -> Control.TEXT
}
