package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import com.mqttsnet.thinglinks.ui.moved
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 正在填写的房间名称
 *
 * @param room 为 null 表示新建
 * @param error 服务端的提示，例如重名
 */
data class RoomNaming(val room: SpaceRoom?, val name: String = room?.roomName.orEmpty(), val missing: Boolean = false, val error: String? = null) {
    val changed get() = name != room?.roomName.orEmpty()
}

class RoomManageViewModel(private val client: ThingLinks, private val id: String) : ViewModel() {
    val access = client.access.state
    val space = Loader(viewModelScope) { client.spaces.detail(id) }
    val submission = Submission(viewModelScope, ::handleFailure)
    private val mutableNaming = MutableStateFlow<RoomNaming?>(null)
    val naming = mutableNaming.asStateFlow()

    fun edit(naming: RoomNaming?) {
        mutableNaming.value = naming
    }

    fun saveName() {
        val naming = naming.value ?: return
        if (naming.name.isBlank()) return edit(naming.copy(missing = true))
        submission.launch(NAME) {
            if (naming.room == null) client.spaces.createRoom(id, naming.name) else client.spaces.renameRoom(id, naming.room.id, naming.name)
            mutableNaming.value = null
            space.load()
        }
    }

    fun delete(roomId: String) = submission.launch {
        client.spaces.deleteRoom(id, roomId)
        space.load()
    }

    /** 先显示新的顺序，失败时恢复 */
    fun move(from: Int, to: Int) {
        val before = (space.state.value as? LoadState.Loaded)?.value ?: return
        val room = before.rooms.getOrNull(from) ?: return
        submission.launch(MOVE) {
            space.show(before.copy(rooms = before.rooms.moved(from, to)))
            try {
                client.spaces.moveRoom(id, room.id, to)
            } catch (error: ApiException) {
                space.show(before)
                throw error
            }
        }
    }

    /** 填名称的弹窗开着时，原因显示在弹窗里，底部的短提示会被挡住 */
    private fun handleFailure(error: ApiException): Boolean {
        if (space.handleSpaceError(error)) {
            mutableNaming.value = null
            return true
        }
        val typing = naming.value != null
        mutableNaming.update { it?.copy(error = error.message) }
        return typing
    }

    companion object {
        const val NAME = "name"
        const val MOVE = "move"
    }
}
