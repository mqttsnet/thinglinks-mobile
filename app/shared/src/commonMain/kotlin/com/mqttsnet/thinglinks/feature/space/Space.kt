package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.core.model.ConnectStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class SpaceSummary(val id: String, val spaceName: String, val memberCount: Int = 0, val deviceCount: Int = 0)

@Serializable
public data class SpaceDetail(val id: String, val spaceName: String, val devices: List<SpaceDevice> = emptyList())

@Serializable
public data class SpaceDevice(
    val deviceIdentification: String,
    val deviceName: String? = null,
    val productName: String? = null,
    @SerialName("connectStatus") private val connectStatusValue: Int? = null,
) {
    val connectStatus: ConnectStatus get() = ConnectStatus.of(connectStatusValue)
}
