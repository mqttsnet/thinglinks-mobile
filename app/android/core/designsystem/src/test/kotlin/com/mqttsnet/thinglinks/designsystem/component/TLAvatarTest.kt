package com.mqttsnet.thinglinks.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals

class TLAvatarTest {
    @Test
    fun firstCharacter() {
        assertEquals(listOf("小", "L", "😀", ""), listOf(" 小禾", "Lin", "😀表情", " ").map { it.initial() })
    }
}
