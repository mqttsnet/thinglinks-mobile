package com.mqttsnet.thinglinks.feature.space

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeviceGroupTest {
    private fun device(id: String, room: String? = null, status: Int? = 1) = SpaceDevice(id, roomId = room, connectStatusValue = status)

    @Test
    fun groupsByRoom() {
        val rooms = listOf(SpaceRoom("b", "泵房"), SpaceRoom("a", "温室"), SpaceRoom("c", "空房间"))
        val devices = listOf(device("1"), device("2", "a", status = 2), device("3", "b"), device("4", "a"), device("5", "已删除的房间"))
        val groups = SpaceDetail("1", "示范园", rooms = rooms, devices = devices).deviceGroups()
        assertEquals(listOf("泵房", "温室", "空房间", null), groups.map { it.room?.roomName })
        assertEquals(listOf(listOf("3"), listOf("2", "4"), emptyList(), listOf("1", "5")), groups.map { group -> group.devices.map { it.deviceIdentification } })
        assertEquals(listOf(1, 1, 0, 2), groups.map { it.online })
        assertEquals(emptyList(), SpaceDetail("1", "空").deviceGroups())
        assertTrue(SpaceDetail("1", "全都分配了", rooms = rooms, devices = listOf(device("3", "b"))).deviceGroups().none { it.room == null })
    }
}
