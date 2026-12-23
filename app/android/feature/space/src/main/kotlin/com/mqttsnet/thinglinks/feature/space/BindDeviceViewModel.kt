package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 可以绑定的设备。绑定成功的留在列表里，显示“已绑定”
 *
 * @param keyword 这份列表是按什么搜的，加载更多时要用同一个
 * @param version 每次重新加载都不同，界面靠它知道要重新加载下一页
 * @param nextPage 还要加载的页码，没有更多时为 null
 */
data class BindList(
    val keyword: String = "",
    val version: Int = 0,
    val devices: List<BindableDevice> = emptyList(),
    val bound: Set<String> = emptySet(),
    val nextPage: Int? = 1,
    private val pageSize: Int = 1,
) {
    private fun waiting(bound: Set<String>) = devices.count { it.deviceIdentification !in bound }

    /** 接上第 [page] 页 */
    fun append(page: Int, result: BindableDevices): BindList {
        val known = devices.map { it.deviceIdentification }.toSet()
        val added = result.devices.filter { it.deviceIdentification !in known }
        val list = copy(devices = devices + added, pageSize = maxOf(pageSize, result.devices.size))
        return list.copy(
            nextPage = when {
                !result.hasMore -> null
                added.isEmpty() -> page + 1
                else -> list.waiting(bound) / list.pageSize + 1
            },
        )
    }

    /**
     * 绑定过的设备不再出现在服务端的列表里，后面的设备会往前挪。
     * 所以下一页按还没绑定的数量重新算，重复的由 [append] 去掉，这样不会漏
     */
    fun bind(device: String): BindList {
        val bound = bound + device
        return copy(bound = bound, nextPage = nextPage?.let { waiting(bound) / pageSize + 1 })
    }
}

class BindDeviceViewModel(private val client: ThingLinks, private val id: String) : ViewModel() {
    private val mutableKeyword = MutableStateFlow("")
    val keyword = mutableKeyword.asStateFlow()
    private var version = 0
    val list = Loader(viewModelScope) {
        val keyword = keyword.value
        BindList(keyword, ++version).append(1, client.spaces.bindableDevices(id, keyword))
    }
    val submission = Submission(viewModelScope, list::handleSpaceError)
    private val mutableMoreError = MutableStateFlow<String?>(null)

    /** 加载更多失败的原因，点重试再加载 */
    val moreError = mutableMoreError.asStateFlow()
    private var typing: Job? = null
    private var more: Job? = null

    init {
        list.load()
    }

    fun search(text: String) {
        mutableKeyword.value = text
        typing?.cancel()
        typing = viewModelScope.launch {
            delay(300.milliseconds)
            more?.cancel()
            mutableMoreError.value = null
            list.load()
        }
    }

    fun loadMore() {
        val list = current ?: return
        val page = list.nextPage ?: return
        if (more?.isActive == true) return
        mutableMoreError.value = null
        more = viewModelScope.launch {
            try {
                val result = client.spaces.bindableDevices(id, list.keyword, page)
                // 等待时可能又绑定了设备，要接在最新的列表后面
                current?.let { this@BindDeviceViewModel.list.show(it.append(page, result)) }
            } catch (error: ApiException) {
                mutableMoreError.value = error.message
            }
        }
    }

    fun bind(device: String) = submission.launch(device) {
        client.spaces.bindDevice(id, device)
        val before = current ?: return@launch
        list.show(before.bind(device))
        // 上一行会放弃还没返回的搜索，关键字已经变了就重新搜
        if (before.keyword != keyword.value) list.load()
    }

    private val current get() = (list.state.value as? LoadState.Loaded)?.value
}
