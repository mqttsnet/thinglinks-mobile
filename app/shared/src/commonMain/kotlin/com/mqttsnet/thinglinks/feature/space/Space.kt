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
    @SerialName("connectStatus") private val connectStatusValue: Int? = null,
) {
    val connectStatus: ConnectStatus get() = ConnectStatus.of(connectStatusValue)
}

/** 空间邀请。[token] 只能使用一次，[expireTime] 是服务端时间，格式 `yyyy-MM-dd HH:mm:ss` */
@Serializable
public data class SpaceInvitation(val scene: String, val token: String, val expireTime: String) {
    /** 避免邀请码随日志输出 */
    override fun toString(): String = "SpaceInvitation(expireTime=$expireTime)"
}
