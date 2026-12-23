package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** @param myId 自己不能对自己做成员管理，用来排除自己这一行 */
data class SpaceContent(val space: SpaceDetail, val myId: String)

class SpaceDetailViewModel(private val client: ThingLinks, private val id: String) : ViewModel() {
    val access = client.access.state
    private var myId: String? = null
    val detail = Loader(viewModelScope) {
        val me = myId ?: client.users.me().id.also { myId = it }
        SpaceContent(client.spaces.detail(id), me)
    }
    val submission = Submission(viewModelScope, detail::handleSpaceError)
    private val mutableClosed = MutableStateFlow(false)

    /** 已经退出或删除，页面应当关闭 */
    val closed = mutableClosed.asStateFlow()

    fun setAdmin(userId: String, admin: Boolean) = submission.launch {
        client.spaces.setAdmin(id, userId, admin)
        detail.load()
    }

    fun removeMember(userId: String) = submission.launch {
        client.spaces.removeMember(id, userId)
        detail.load()
    }

    fun leave() = submission.launch {
        client.spaces.leave(id)
        mutableClosed.value = true
    }

    fun delete() = submission.launch {
        client.spaces.delete(id)
        mutableClosed.value = true
    }
}
