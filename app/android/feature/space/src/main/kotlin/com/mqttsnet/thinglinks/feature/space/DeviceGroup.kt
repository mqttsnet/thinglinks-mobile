package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.core.model.ConnectStatus

/** 同一个房间里的设备，[room] 为 null 表示没有分配房间 */
data class DeviceGroup(val room: SpaceRoom?, val devices: List<SpaceDevice>) {
    val online: Int get() = devices.count { it.connectStatus == ConnectStatus.ONLINE }
}

/** 按房间的顺序分组，没有设备的房间也保留；没有分配的放最后，没有这样的设备时不出现这一组 */
fun SpaceDetail.deviceGroups(): List<DeviceGroup> {
    val byRoom = devices.groupBy { device -> device.roomId?.takeIf { id -> rooms.any { it.id == id } } }
    val unassigned = byRoom[null].orEmpty()
    return rooms.map { DeviceGroup(it, byRoom[it.id].orEmpty()) } + listOf(DeviceGroup(null, unassigned)).filter { it.devices.isNotEmpty() }
}
