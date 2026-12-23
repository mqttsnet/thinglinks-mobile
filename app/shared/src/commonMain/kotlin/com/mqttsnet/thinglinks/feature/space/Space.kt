package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.core.model.ConnectStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class SpaceSummary(
    val id: String,
    val spaceName: String,
    val fullName: String? = null,
    val memberCount: Int = 0,
    val deviceCount: Int = 0,
    @SerialName("memberType") private val memberType: Int? = null,
) {
    val role: SpaceRole get() = SpaceRole.of(memberType)
}

@Serializable
public data class SpaceDetail(
    val id: String,
    val spaceName: String,
    val fullName: String? = null,
    val remark: String? = null,
    val members: List<SpaceMember> = emptyList(),
    /** 按显示顺序排列 */
    val rooms: List<SpaceRoom> = emptyList(),
    /** 包括跟随网关进入空间的子设备 */
    val devices: List<SpaceDevice> = emptyList(),
    @SerialName("memberType") private val memberType: Int? = null,
) {
    /** 我在这个空间的角色 */
    val role: SpaceRole get() = SpaceRole.of(memberType)
}

@Serializable
public data class SpaceMember(val userId: String, val nickName: String? = null, @SerialName("memberType") private val memberType: Int? = null) {
    val role: SpaceRole get() = SpaceRole.of(memberType)
}

@Serializable
public data class SpaceDevice(
    val deviceIdentification: String,
    val deviceName: String? = null,
    val productName: String? = null,
    /** 设备在这个空间里的名称，没有设置时为空 */
    val deviceAlias: String? = null,
    /** 为空表示没有分配房间 */
    val roomId: String? = null,
    /** 子设备随网关进入空间，不能单独解绑 */
    val followsGateway: Boolean = false,
    val gatewayIdentification: String? = null,
    @SerialName("nodeType") private val nodeType: Int? = null,
    @SerialName("connectStatus") private val connectStatusValue: Int? = null,
) {
    val connectStatus: ConnectStatus get() = ConnectStatus.of(connectStatusValue)
    val isGateway: Boolean get() = nodeType == GATEWAY

    /** 界面上显示的名称 */
    val displayName: String get() = listOf(deviceAlias, deviceName).firstOrNull { !it.isNullOrBlank() } ?: deviceIdentification
}

private const val GATEWAY = 1

@Serializable
public data class SpaceRoom(val id: String, val roomName: String)

/** 企业名下还没有放进空间的设备 */
@Serializable
public data class BindableDevice(
    val deviceIdentification: String,
    val deviceName: String? = null,
    val productName: String? = null,
    @SerialName("nodeType") private val nodeType: Int? = null,
    @SerialName("connectStatus") private val connectStatusValue: Int? = null,
) {
    val connectStatus: ConnectStatus get() = ConnectStatus.of(connectStatusValue)
    val isGateway: Boolean get() = nodeType == GATEWAY
    val displayName: String get() = deviceName?.ifBlank { null } ?: deviceIdentification
}

public data class BindableDevices(val devices: List<BindableDevice>, val hasMore: Boolean)
