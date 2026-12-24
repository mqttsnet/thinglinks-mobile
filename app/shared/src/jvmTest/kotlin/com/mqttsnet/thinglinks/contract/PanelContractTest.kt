package com.mqttsnet.thinglinks.contract

import com.mqttsnet.thinglinks.feature.panel.PanelItem
import com.mqttsnet.thinglinks.feature.panel.PanelSize
import com.mqttsnet.thinglinks.feature.panel.Panels
import com.mqttsnet.thinglinks.feature.panel.Property
import com.mqttsnet.thinglinks.feature.panel.panelType
import com.mqttsnet.thinglinks.feature.panel.switchValues
import com.mqttsnet.thinglinks.feature.panel.validValue
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals

/** 面板规则，用例和小程序共用 */
class PanelContractTest {
    @Serializable
    private data class Item(
        val id: String,
        val type: String,
        val size: String,
        val title: String?,
        val icon: String?,
        val locked: Boolean,
        val bind: Map<String, String>,
        val items: List<String>,
        val options: Map<String, String>,
        val fallback: String?,
    )

    @Serializable
    private data class ParseCase(val name: String, val text: String, val items: List<Item>?)

    private val sizes = mapOf("1x1" to PanelSize.SMALL, "2x1" to PanelSize.WIDE, "2x2" to PanelSize.LARGE)

    @Test
    fun parses() = contractCases<ParseCase>("panel-parse.json").forEach { case ->
        val expected = case.items?.map { PanelItem(it.id, it.type, sizes.getValue(it.size), it.title, it.icon, it.locked, it.bind, it.items, it.options, it.fallback) }
        assertEquals(expected, Panels.parse(case.text, "zh-CN"), case.name)
    }

    @Serializable
    private data class Placed(val id: String, val type: String, val size: String, val value: String? = null, val fallback: String? = null)

    @Serializable
    private data class LayoutCase(
        val name: String,
        val items: List<Placed>,
        val supported: Set<String>,
        val properties: Map<String, Property>,
        val rows: List<List<String>>,
        val outdated: List<String>,
    )

    @Test
    fun layouts() = contractCases<LayoutCase>("panel-layout.json").forEach { case ->
        val items = case.items.map { PanelItem(it.id, it.type, sizes.getValue(it.size), bind = listOfNotNull(it.value?.let { ref -> "value" to ref }).toMap(), fallback = it.fallback) }
        val layout = Panels.layout(items, case.supported, case.properties)
        assertEquals(case.rows, layout.rows.map { row -> row.items.map { "${it.id}:${it.type}" } }, case.name)
        assertEquals(case.outdated, layout.outdated.map { it.id }, case.name)
    }

    @Serializable
    private data class SwitchCase(val name: String, val enumlist: String, val on: String?, val off: String?, val states: Map<String, Boolean?>)

    @Test
    fun switches() = contractCases<SwitchCase>("switch-values.json").forEach { case ->
        val values = Property("x", datatype = "string", enumlist = case.enumlist).switchValues
        assertEquals(case.on to case.off, values?.on to values?.off, case.name)
        assertEquals(case.states, case.states.mapValues { values?.isOn(it.key) }, case.name)
    }

    @Serializable
    private data class ValueCase(val name: String, val datatype: String, val enumlist: String? = null, val text: String?, val value: String?)

    @Test
    fun values() = contractCases<ValueCase>("property-values.json").forEach {
        assertEquals(it.value, Property("x", datatype = it.datatype, enumlist = it.enumlist).validValue(it.text), it.name)
    }

    @Serializable
    private data class TypeCase(val name: String, val property: Property, val type: String)

    @Test
    fun chooses() = contractCases<TypeCase>("panel-types.json").forEach { assertEquals(it.type, it.property.panelType, it.name) }
}
