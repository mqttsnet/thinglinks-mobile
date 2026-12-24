package com.mqttsnet.thinglinks.feature.home

import com.mqttsnet.thinglinks.feature.space.SpaceDevice
import com.mqttsnet.thinglinks.testing.ServerTest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class FavoriteTest : ServerTest() {
    private fun device(id: String, status: Int? = 1) = SpaceDevice(id, connectStatusValue = status)

    private fun reply(id: String) = """{"deviceIdentification":"$id"}"""

    @Test
    fun favorites() {
        val devices = (1..25).map { device("$it") }
        var draft = FavoriteDraft.of(listOf(devices[4], devices[2]), devices)
        assertEquals(listOf("5", "3"), draft.selected.map { it.deviceIdentification })
        assertEquals(23, draft.others.size)
        assertEquals(draft, draft.add(devices[4]), "已经选中的不会重复加入")
        devices.filter { it !in draft.selected }.forEach { draft = draft.add(it) }
        assertEquals(20, draft.selected.size)
        assertTrue(draft.full)
        assertEquals(5, draft.others.size)
        draft = draft.move(1, 0).remove(devices[4])
        assertEquals("3", draft.selected.first().deviceIdentification)
        assertFalse(draft.full)
        assertEquals(devices[4], draft.others.last())
        assertEquals(25, (draft.selected + draft.others).toSet().size)
    }

    @Test
    fun counts() {
        val counts = DeviceCounts.of(listOf(1, 1, 2, 0, null, 9).mapIndexed { index, status -> device("$index", status = status) })
        assertEquals(DeviceCounts(total = 6, online = 2, offline = 1, unconnected = 1), counts)
    }

    @Test
    fun editFavorites() = test {
        replies["GET /mobile/space/11"] = ok("""{"id":"11","spaceName":"示范园","devices":[${listOf("d1", "d2", "d3").joinToString(transform = ::reply)}]}""")
        replies["GET /mobile/space/11/favorites"] = ok("[${reply("d2")}]")
        val model = FavoriteEditViewModel(client(), "11")
        model.original.settled()
        val draft = model.draft.value!!
        model.change { add(others.first()) }
        model.change { move(1, 0) }
        assertEquals(listOf("d1", "d2"), model.draft.value!!.selected.map { it.deviceIdentification })
        // 再加载一次也不会覆盖正在编辑的内容
        model.original.load()
        delay(150)
        assertNotEquals(draft, model.draft.value)
        model.save()
        model.change { remove(selected.first()) }
        model.submission.idle()
        assertEquals("""{"deviceIdentifications":["d1","d2"]}""", calls.last().substringAfter(' ').substringAfter(' '))
        assertTrue(model.saved.value)
        assertEquals(2, model.draft.value!!.selected.size, "提交时不能再改")
    }
}
