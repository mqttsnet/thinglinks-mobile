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

/** 开关的两个取值，下发时原样使用 */
public data class SwitchValues(val on: String, val off: String) {
    /** 当前是不是打开，认不出来时为 null */
    public fun isOn(value: String?): Boolean? = when {
        value.equals(on, ignoreCase = true) -> true
        value.equals(off, ignoreCase = true) -> false
        else -> null
    }
}

/** CLOSED 是合闸，所以是开；CLOSE 是关闭，所以是关 */
private val ON_WORDS = setOf("ON", "1", "OPEN", "TRUE", "RUN", "CLOSED")
private val OFF_WORDS = setOf("OFF", "0", "CLOSE", "FALSE", "STOP", "OPENED")

/** 看不出哪个是开、哪个是关时为 null，不能用开关。规则由 contracts/cases/switch-values.json 约束 */
public val Property.switchValues: SwitchValues?
    get() {
        val values = options.takeIf { it.size == 2 } ?: return null
        val on = values.find { it.uppercase() in ON_WORDS } ?: return null
        val off = values.find { it.uppercase() in OFF_WORDS } ?: return null
        return SwitchValues(on, off)
    }

/** 不用各平台自带的解析，它们对 `1f`、`0x10`、`Infinity` 的处理不一样 */
private val NUMBER = Regex("""[+-]?(\d+\.?\d*|\.\d+)([eE][+-]?\d+)?""")

/** 能显示的值。没有数据，或者数值属性上报的不是数字时为 null，界面显示“—”。规则由 contracts/cases/property-values.json 约束 */
public fun Property.validValue(text: String?): String? {
    val value = text?.trim()?.ifEmpty { null } ?: return null
    val isNumber = options.isEmpty() && (datatype == "int" || datatype == "decimal")
    return value.takeIf { !isNumber || NUMBER.matches(it) }
}

/** 没有配置面板时，按物模型自动选择控件。规则由 contracts/cases/thing-model.json 约束。 */
public fun Property.control(): Control = when {
    method?.contains('W') != true -> Control.READONLY
    switchValues != null -> Control.SWITCH
    options.isNotEmpty() -> Control.SELECT
    datatype == "int" || datatype == "decimal" -> if (min.isNullOrBlank() || max.isNullOrBlank()) Control.NUMBER else Control.SLIDER
    else -> Control.TEXT
}
