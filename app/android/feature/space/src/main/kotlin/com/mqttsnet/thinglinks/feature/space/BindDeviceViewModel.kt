package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 可以绑定的设备。绑定成功的留在列表里，显示“已绑定” */
class BindDeviceViewModel(private val client: ThingLinks, private val id: String) : ViewModel() {
    private val mutableKeyword = MutableStateFlow("")
    val keyword = mutableKeyword.asStateFlow()
    private val mutableBound = MutableStateFlow(emptySet<String>())

    /** 在这个页面里绑定过的 */
    val bound = mutableBound.asStateFlow()

    /** 每次搜索都换一个新的分页，第一页加载好才换上，期间还显示原来的 */
    val devices = Loader(viewModelScope) {
        val pager = client.spaces.bindablePager(id, keyword.value)
        pager.refresh()
        pager.state.value.error?.let { throw it }
        // 等待时又绑定了的，服务端的列表里已经没有了
        bound.value.forEach(pager::markGone)
        pager
    }
    val submission = Submission(viewModelScope, devices::handleSpaceError)
    private var typing: Job? = null

    init {
        devices.load()
    }

    fun search(text: String) {
        mutableKeyword.value = text
        typing?.cancel()
        typing = viewModelScope.launch {
            delay(300.milliseconds)
            devices.load()
        }
    }

    fun loadMore() {
        viewModelScope.launch { pager?.loadMore() }
    }

    fun bind(device: String) = submission.launch(device) {
        client.spaces.bindDevice(id, device)
        mutableBound.update { it + device }
        pager?.markGone(device)
    }

    private val pager get() = (devices.state.value as? LoadState.Loaded)?.value
}
