package com.mqttsnet.thinglinks.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class ReorderTest {
    @Test
    fun reorder() {
        val list = listOf("a", "b", "c", "d")
        assertEquals(listOf("b", "a", "c", "d"), list.moved(0, 1))
        assertEquals(listOf("a", "c", "b", "d"), list.moved(2, 1))
        assertEquals(listOf("b", "c", "d", "a"), list.moved(0, 3))
        assertEquals(listOf("d", "a", "b", "c"), list.moved(3, 0))
        listOf(0 to -1, 3 to 4, 1 to 1, 9 to 0).forEach { (from, to) -> assertEquals(list, list.moved(from, to)) }
    }
}
