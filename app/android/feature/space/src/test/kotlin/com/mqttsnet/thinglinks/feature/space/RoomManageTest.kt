package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.testing.ServerTest
import com.mqttsnet.thinglinks.ui.LoadState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RoomManageTest : ServerTest() {
    @Test
    fun manageRooms() = test {
        replies["GET /mobile/space/11"] = ok(spaceJson(rooms = ROOMS))
        val model = RoomManageViewModel(client(), "11")
        fun names() = (model.space.state.value as LoadState.Loaded).value.rooms.map { it.roomName }
        model.space.load()
        model.space.settled()
        // 先显示新的顺序，成功后保持
        model.move(0, 1)
        yield()
        assertEquals(listOf("泵房", "温室", "配电间"), names())
        assertEquals(0, count("PUT"), "还没提交就先显示新的顺序")
        model.move(0, 2)
        assertEquals(listOf("泵房", "温室", "配电间"), names(), "上一次还没完成时不能再移动")
        model.submission.idle()
        assertEquals("""PUT /mobile/space/11/rooms/r1 {"sortValue":1}""", calls.last())
        // 失败时恢复
        replies["PUT /mobile/space/11/rooms/r3"] = 502 to "<html>"
        model.move(2, 0)
        yield()
        assertEquals(listOf("配电间", "泵房", "温室"), names())
        assertEquals("UNAVAILABLE", model.submission.errors.first())
        assertEquals(listOf("泵房", "温室", "配电间"), names())

        // 名称必填；重名时原因显示在弹窗里，弹窗不关
        model.edit(RoomNaming(room = null))
        model.saveName()
        assertTrue(model.naming.value!!.missing)
        replies["POST /mobile/space/11/rooms"] = failure(400, "已经有同名的房间")
        model.edit(RoomNaming(room = null, name = "温室"))
        model.saveName()
        model.submission.idle()
        assertEquals("已经有同名的房间", model.naming.value?.error)
        assertNull(withTimeoutOrNull(100) { model.submission.errors.first() }, "不再重复弹短提示")
        replies["POST /mobile/space/11/rooms"] = ok("\"r4\"")
        val loads = count("GET /mobile/space/11 ")
        model.saveName()
        model.submission.idle()
        assertNull(model.naming.value)
        until("保存后刷新") { count("GET /mobile/space/11 ") == loads + 1 }

        // 改名
        model.edit(RoomNaming(SpaceRoom("r1", "温室")))
        assertEquals("温室", model.naming.value!!.name)
        model.edit(model.naming.value!!.copy(name = " 新温室 "))
        model.saveName()
        model.submission.idle()
        assertTrue("""PUT /mobile/space/11/rooms/r1 {"roomName":"新温室"}""" in calls)
        // 空间没了：弹窗关掉，由页面说明
        replies["PUT /mobile/space/11/rooms/r1"] = failure(100300001, "空间不存在")
        model.edit(RoomNaming(SpaceRoom("r1", "温室"), "x"))
        model.saveName()
        model.submission.idle()
        assertNull(model.naming.value)
        assertEquals(SpaceError.GONE, assertIs<LoadState.Failed>(model.space.state.value).error.spaceError)
    }
}
