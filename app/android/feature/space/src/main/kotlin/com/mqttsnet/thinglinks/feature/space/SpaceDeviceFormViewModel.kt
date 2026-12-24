package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** @param roomId 为 null 表示不分配房间 */
data class SpaceDeviceForm(val alias: String, val roomId: String?)

class SpaceDeviceFormViewModel(private val client: ThingLinks, private val id: String, private val deviceId: String) : ViewModel() {
    private val mutableForm = MutableStateFlow<SpaceDeviceForm?>(null)

    /** 设备已经不在这个空间里时一直为 null */
    val form = mutableForm.asStateFlow()
    private var initial: SpaceDeviceForm? = null

    /** 可以选的房间。身份变化后会再加载一次，不覆盖正在填写的内容 */
    val rooms = Loader(viewModelScope) {
        val space = client.spaces.detail(id)
        space.devices.find { it.deviceIdentification == deviceId }?.let { device ->
            // 原来的房间已经删除时，当作没有分配
            val roomId = device.roomId?.takeIf { room -> space.rooms.any { it.id == room } }
            val loaded = SpaceDeviceForm(device.deviceAlias.orEmpty(), roomId)
            if (mutableForm.compareAndSet(null, loaded)) initial = loaded
        }
        space.rooms
    }
    val submission = Submission(viewModelScope, rooms::handleSpaceError)
    private val mutableSaved = MutableStateFlow(false)
    val saved = mutableSaved.asStateFlow()

    init {
        rooms.load()
    }

    fun change(form: SpaceDeviceForm) {
        mutableForm.value = form
    }

    /** 有没有还没保存的内容 */
    fun changed(form: SpaceDeviceForm?) = form != null && !saved.value && form != initial

    fun save() {
        val form = form.value ?: return
        submission.launch {
            client.spaces.updateDevice(id, deviceId, form.alias, form.roomId)
            mutableSaved.value = true
        }
    }
}
