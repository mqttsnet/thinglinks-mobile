package com.mqttsnet.thinglinks.feature.home

import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.feature.space.SpaceDevice

/** 按连接状态统计。状态未知的只算进总数，不归到任何一类 */
data class DeviceCounts(val total: Int, val online: Int, val offline: Int, val unconnected: Int) {
    companion object {
        fun of(devices: List<SpaceDevice>) = DeviceCounts(
            devices.size,
            devices.count { it.connectStatus == ConnectStatus.ONLINE },
            devices.count { it.connectStatus == ConnectStatus.OFFLINE },
            devices.count { it.connectStatus == ConnectStatus.UNCONNECTED },
        )
    }
}
