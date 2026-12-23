package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.HomeSpaceStore
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** @param myId 我的用户编号，用来认出成员里的自己 */
data class SpaceContent(val space: SpaceDetail, val myId: String)

class SpaceDetailViewModel(private val client: ThingLinks, private val store: HomeSpaceStore, private val id: String) : ViewModel() {
    val access = client.access.state
    private var myId: String? = null
    val detail = Loader(viewModelScope) {
        val me = myId ?: client.users.me().id.also { myId = it }
        SpaceContent(client.spaces.detail(id), me)
    }
    val submission = Submission(viewModelScope, detail::handleSpaceError)
    private val mutableOnHome = MutableStateFlow(store.load() == id)

    /** 首页是不是正在显示这个空间 */
    val onHome = mutableOnHome.asStateFlow()
    private val mutableClosed = MutableStateFlow(false)

    /** 已经退出或删除，页面应当关闭 */
    val closed = mutableClosed.asStateFlow()

    fun showOnHome() {
        store.save(id)
        mutableOnHome.value = true
    }

    /** 转让后我变成管理员，重新加载才能更新能做的事 */
    fun transfer(userId: String) = submission.launch(TRANSFER) {
        client.spaces.transfer(id, userId)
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

    companion object {
        const val TRANSFER = "transfer"
    }
}
