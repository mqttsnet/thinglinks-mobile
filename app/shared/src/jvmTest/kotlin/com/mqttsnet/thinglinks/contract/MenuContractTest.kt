package com.mqttsnet.thinglinks.contract

import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.feature.dict.DictItem
import com.mqttsnet.thinglinks.feature.menu.Menu
import com.mqttsnet.thinglinks.feature.menu.Router
import com.mqttsnet.thinglinks.feature.menu.menusOf
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlin.test.Test
import kotlin.test.assertEquals

/** 菜单、字典和语言的规则，用例和小程序共用 */
class MenuContractTest {
    @Serializable
    private data class Shown(val code: String, val title: String? = null, val icon: String? = null, val link: String? = null)

    @Serializable
    private data class MenuCase(val name: String, val codes: Set<String>, val routers: List<Router>?, val tabs: List<Shown>, val entries: List<Shown>)

    @Test
    fun menus() = contractCases<MenuCase>("menus.json").forEach { case ->
        val menus = menusOf(case.routers, case.codes)
        fun List<Menu>.shown() = map { Shown(it.code, it.title, it.icon, it.link) }
        assertEquals(case.tabs to case.entries, menus.tabs.shown() to menus.entries.shown(), case.name)
    }

    @Serializable
    private data class DictCase(val name: String, val data: JsonObject, val language: String, val text: String, val tone: String, val enabled: Boolean)

    /** 平台返回的字段比 App 用到的多，和请求层一样忽略 */
    private val lenient = Json { ignoreUnknownKeys = true }

    @Test
    fun dictItems() = contractCases<DictCase>("dict-items.json").forEach { case ->
        val item = lenient.decodeFromJsonElement<DictItem>(case.data)
        assertEquals(listOf(case.text, case.tone, case.enabled), listOf(item.text(case.language), item.tone.name.lowercase(), item.enabled), case.name)
    }

    @Serializable
    private data class LanguageCase(val name: String, val chosen: String?, val system: List<String>, val language: String)

    @Test
    fun languages() = contractCases<LanguageCase>("languages.json").forEach { assertEquals(it.language, AppLanguage.resolve(it.chosen, it.system).code, it.name) }

    @Serializable
    private data class DateTimeCase(
        val name: String,
        val text: String,
        @SerialName("zh-CN") val chinese: String,
        @SerialName("en-US") val english: String,
    )

    @Test
    fun dateTimes() = contractCases<DateTimeCase>("date-times.json").forEach {
        assertEquals(listOf(it.chinese, it.english), AppLanguage.entries.map { language -> language.dateTime(it.text) }, it.name)
    }
}
