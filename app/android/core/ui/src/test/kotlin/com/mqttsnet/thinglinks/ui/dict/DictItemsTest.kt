package com.mqttsnet.thinglinks.ui.dict

import com.mqttsnet.thinglinks.feature.dict.DictItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DictItemsTest {
    private val items = listOf(DictItem("1", "提示"), DictItem("2", "一般"), DictItem("0", "旧的", state = false))

    @Test
    fun listsOnlyEnabledItems() = assertEquals(listOf("1", "2"), items.choices(selected = null).map { it.key })

    @Test
    fun keepsTheCurrentValue() {
        val retired = items.choices(selected = "0")
        assertEquals(listOf("1", "2", "0"), retired.map { it.key })
        assertFalse(retired.last().enabled, "停用的还显示，但不能再选")
        val removed = items.choices(selected = "9").last()
        assertEquals("9", removed.text("zh-CN"), "字典里已经删掉的显示原值")
        assertFalse(removed.enabled)
        assertEquals(listOf("1", "2"), items.choices(selected = "1").map { it.key }, "换成别的以后就选不回来了")
    }
}
