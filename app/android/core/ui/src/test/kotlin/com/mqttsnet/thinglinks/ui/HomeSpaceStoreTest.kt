package com.mqttsnet.thinglinks.ui

import com.mqttsnet.thinglinks.feature.space.SpaceSummary
import com.mqttsnet.thinglinks.testing.MemoryPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeSpaceStoreTest {
    private fun space(id: String) = SpaceSummary(id, "空间$id")

    @Test
    fun homeSpace() {
        val spaces = listOf(space("1"), space("2"))
        assertEquals("2", homeSpaceOf(spaces, "2")?.id)
        assertEquals("1", homeSpaceOf(spaces, null)?.id, "没有记录时用第一个")
        assertEquals("1", homeSpaceOf(spaces, "9")?.id, "记录的空间已经不在时用第一个")
        assertNull(homeSpaceOf(emptyList(), "1"))
        val preferences = MemoryPreferences()
        HomeSpaceStore(preferences, "7").save("2")
        assertEquals(mapOf("homeSpace.7" to "2"), preferences.values.toMap())
        assertEquals("2", HomeSpaceStore(preferences, "7").load())
        assertNull(HomeSpaceStore(preferences, "8").load(), "每家企业各记一个")
    }
}
