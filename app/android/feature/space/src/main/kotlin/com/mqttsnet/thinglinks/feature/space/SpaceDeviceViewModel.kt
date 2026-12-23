package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * @param device 已经不在这个空间里时为 null
 * @param gateway 所属网关的名称
 */
data class SpaceDeviceContent(val role: SpaceRole, val device: SpaceDevice?, val gateway: String?)

class SpaceDeviceViewModel(private val client: ThingLinks, private val id: String, private val deviceId: String) : ViewModel() {
    val access = client.access.state
    val content = Loader(viewModelScope) {
        val space = client.spaces.detail(id)
        val device = space.devices.find { it.deviceIdentification == deviceId }
        val gateway = device?.gatewayIdentification?.ifBlank { null }
        SpaceDeviceContent(space.role, device, gateway?.let { found -> space.devices.find { it.deviceIdentification == found }?.displayName ?: found })
    }

    /** 首页常用设备的标识，要有首页权限才加载 */
    val favorites = Loader(viewModelScope) { client.spaces.favorites(id).map { it.deviceIdentification } }

    /** 只有网关才加载 */
    val children = Loader(viewModelScope) { client.spaces.childDevices(id, deviceId) }
    val submission = Submission(viewModelScope, content::handleSpaceError)
    private val mutableClosed = MutableStateFlow(false)

    /** 已经解绑，页面应当关闭 */
    val closed = mutableClosed.asStateFlow()

    /** 接口是整体保存，所以先取最新的，避免盖掉在别的手机上改的 */
    fun setFavorite(favorite: Boolean) = submission.launch {
        val latest = client.spaces.favorites(id).map { it.deviceIdentification }
        val devices = if (favorite) (latest + deviceId).distinct() else latest - deviceId
        client.spaces.saveFavorites(id, devices)
        favorites.show(devices)
    }

    fun unbind() = submission.launch {
        client.spaces.unbindDevice(id, deviceId)
        mutableClosed.value = true
    }
}
