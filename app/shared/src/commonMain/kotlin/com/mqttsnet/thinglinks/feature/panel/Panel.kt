package com.mqttsnet.thinglinks.feature.panel

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** 占用的格子，手机固定两列 */
public enum class PanelSize(internal val code: String) { SMALL("1x1"), WIDE("2x1"), LARGE("2x2") }

/**
 * 面板里的一个组件。取值范围、枚举、写入命令和危险等级不在这里，都从物模型读取。
 *
 * @property bind 槽位 → `服务编码.属性编码`，命令是 `cmd:服务编码.命令编码`
 * @property items 能绑定多个的组件用它
 * @property fallback App 不认识 [type] 时换成哪个类型
 */
public data class PanelItem(
    val id: String,
    val type: String,
    val size: PanelSize = PanelSize.WIDE,
    val title: String? = null,
    val icon: String? = null,
    val locked: Boolean = false,
    val bind: Map<String, String> = emptyMap(),
    val items: List<String> = emptyList(),
    val options: Map<String, String> = emptyMap(),
    val fallback: String? = null,
)

/** 一行，一个占满整行的组件，或者两个小的 */
public data class PanelRow(val items: List<PanelItem>)

/** @property outdated App 版本太低显示不了的，提示用户更新 */
public data class PanelLayout(val rows: List<PanelRow>, val outdated: List<PanelItem>)

/** 规则由 contracts/cases/panel-parse.json 和 panel-layout.json 约束 */
public object Panels {
    private const val SCHEMA = "tl-panel/1"
    private const val MAX_ITEMS = 60
    private const val MAX_LENGTH = 64 * 1024

    /**
     * 解析面板描述。某一项写错了只跳过这一项。整份看不懂时返回 null，这时用缓存或自动面板。
     *
     * @param language 标题有多种语言时用哪种，例如 `zh-CN`
     */
    public fun parse(text: String, language: String): List<PanelItem>? {
        if (text.length > MAX_LENGTH) return null
        val root = runCatching { Json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null
        if (root.text("schema") != SCHEMA) return null
        val items = root["items"] as? JsonArray ?: return null
        if (items.size > MAX_ITEMS) return null
        return items.mapNotNull { parseItem(it, language) }.distinctBy { it.id }
    }

    private fun parseItem(element: JsonElement, language: String): PanelItem? {
        val item = element as? JsonObject ?: return null
        return PanelItem(
            id = item.text("id") ?: return null,
            type = item.text("type") ?: return null,
            size = PanelSize.entries.find { it.code == item.text("size") } ?: PanelSize.WIDE,
            title = titleOf(item["title"], language),
            icon = item.text("icon"),
            locked = item.text("lock") == "true",
            bind = item.texts("bind"),
            items = (item["items"] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.contentOrNull },
            options = item.texts("opt"),
            fallback = item.text("fallback"),
        )
    }

    private fun titleOf(title: JsonElement?, language: String): String? = when (title) {
        is JsonPrimitive -> title.contentOrNull
        is JsonObject -> title.text(language) ?: title.values.firstNotNullOfOrNull { (it as? JsonPrimitive)?.contentOrNull }
        else -> null
    }

    private fun JsonObject.text(name: String) = (get(name) as? JsonPrimitive)?.contentOrNull?.ifBlank { null }

    private fun JsonObject.texts(name: String): Map<String, String> =
        (get(name) as? JsonObject).orEmpty().mapNotNull { (key, value) -> (value as? JsonPrimitive)?.contentOrNull?.let { key to it } }.toMap()

    /**
     * 按顺序排成行。不认识的组件依次换成：配置里指定的 → 按绑定的属性自动选的 → 不显示，放进 [PanelLayout.outdated]。
     *
     * @param supported 这一端已经注册的组件类型
     * @param properties `服务编码.属性编码` → 物模型属性
     */
    public fun layout(items: List<PanelItem>, supported: Set<String>, properties: Map<String, Property>): PanelLayout {
        val outdated = mutableListOf<PanelItem>()
        val shown = items.mapNotNull { item ->
            val automatic = properties[item.bind["value"]]?.panelType
            val type = listOfNotNull(item.type, item.fallback, automatic).find { it in supported }
            if (type == null) outdated += item
            type?.let { item.copy(type = it) }
        }
        val rows = mutableListOf<PanelRow>()
        var index = 0
        while (index < shown.size) {
            val pair = shown.drop(index).take(2).takeIf { pair -> pair.size == 2 && pair.all { it.size == PanelSize.SMALL } }
            // 单独一个小的会占满整行
            rows += PanelRow(pair ?: listOf(shown[index]))
            index += rows.last().items.size
        }
        return PanelLayout(rows, outdated)
    }
}

private const val MAX_SEGMENTS = 4
private const val MAX_STEPS = 200

/** 没有指定组件时，这个属性用哪个 */
public val Property.panelType: String
    get() = when (control()) {
        Control.READONLY -> "read"
        Control.SWITCH -> "switch"
        Control.SELECT -> if (options.size <= MAX_SEGMENTS) "seg" else "menu"
        Control.SLIDER -> if (steps <= MAX_STEPS) "slider" else "number"
        Control.NUMBER -> "number"
        Control.TEXT -> when (datatype) {
            "DateTime" -> "datetime"
            "jsonObject" -> "json"
            else -> "text"
        }
    }

/** 滑块从头拖到尾有多少步，太多时对不准，改用输入 */
private val Property.steps: Double
    get() {
        val range = (max?.toDoubleOrNull() ?: return Double.MAX_VALUE) - (min?.toDoubleOrNull() ?: return Double.MAX_VALUE)
        return range / (step?.toDoubleOrNull()?.takeIf { it > 0 } ?: 1.0)
    }
