package com.mqttsnet.thinglinks.feature.dict

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** 和标签组件的颜色对应 */
public enum class DictTone { NORMAL, BRAND, OK, WARN, DANGER }

private val TONES: Map<String, DictTone> = mapOf(
    DictTone.OK to "success green lime",
    DictTone.WARN to "warning orange gold yellow volcano",
    DictTone.DANGER to "error danger red magenta",
    DictTone.BRAND to "processing primary blue geekblue cyan purple",
).flatMap { (tone, words) -> words.split(' ').map { it to tone } }.toMap()

/** 字典的一项。规则由 contracts/cases/dict-items.json 约束 */
@Serializable
@ConsistentCopyVisibility
public data class DictItem internal constructor(
    val key: String,
    private val name: String? = null,
    @SerialName("i18nJson") private val translations: String? = null,
    private val cssClass: String? = null,
    private val state: Boolean? = null,
) {
    /** 停用的不能再选，但旧数据里还会出现，要能显示名称 */
    val enabled: Boolean get() = state != false

    /** 平台按 PC 的写法配置，例如 `tag red`、`badge success` */
    val tone: DictTone get() = cssClass.orEmpty().lowercase().split(' ').firstNotNullOfOrNull(TONES::get) ?: DictTone.NORMAL

    /** @param language 界面的语言，例如 `en-US` */
    public fun text(language: String): String {
        val names = translations?.let { runCatching { Json.parseToJsonElement(it) }.getOrNull() } as? JsonObject
        return (names?.get(language) as? JsonPrimitive)?.contentOrNull?.ifBlank { null } ?: name ?: key
    }
}
