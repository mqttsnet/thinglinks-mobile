package com.mqttsnet.thinglinks.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.space.SpaceError
import com.mqttsnet.thinglinks.feature.space.SpaceSummary
import com.mqttsnet.thinglinks.feature.space.spaceError
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.ui.HomeSpaceStore
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.homeSpaceOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** @param current 首页显示的空间，一个空间都没有时为 null */
data class HomeSpaces(val all: List<SpaceSummary>, val current: SpaceSummary?)

/**
 * 首页显示的那个空间的内容。换空间时整个换掉，不会先露出上一个空间的设备
 *
 * @param onGone 空间已经不存在。返回 true 表示正在换另一个空间，先不显示错误
 */
class HomeContent(scope: CoroutineScope, client: ThingLinks, val id: String, onGone: () -> Boolean) {
    val detail = Loader(scope) {
        try {
            client.spaces.detail(id)
        } catch (error: ApiException) {
            if (error.spaceError == SpaceError.GONE && onGone()) awaitCancellation()
            throw error
        }
    }

    /** 和概览分开加载，失败时只影响这一块 */
    val favorites = Loader(scope) { client.spaces.favorites(id) }
}

class HomeViewModel(private val client: ThingLinks, private val store: HomeSpaceStore) : ViewModel() {
    val access = client.access.state
    private val mutableContent = MutableStateFlow<HomeContent?>(null)
    val content = mutableContent.asStateFlow()
    private var gone: String? = null
    val spaces = Loader(viewModelScope) {
        val all = client.spaces.mine()
        HomeSpaces(all, homeSpaceOf(all, store.load())).also(::open)
    }

    fun select(space: SpaceSummary) {
        val loaded = (spaces.state.value as? LoadState.Loaded)?.value ?: return
        val home = loaded.copy(current = space)
        spaces.show(home)
        open(home)
    }

    /** 重新获取空间列表，换一个空间显示。同一个空间只试一次，列表里一直有它时不能反复请求 */
    private fun reloadWithout(id: String): Boolean {
        if (gone == id) return false
        gone = id
        spaces.load()
        return true
    }

    private fun open(home: HomeSpaces) {
        val id = home.current?.id
        if (id == null) {
            mutableContent.value = null
            return
        }
        // 自动选的也记下来，空间列表和详情才知道首页显示的是哪个
        store.save(id)
        val content = content.value?.takeIf { it.id == id } ?: HomeContent(viewModelScope, client, id) { reloadWithout(id) }
        mutableContent.value = content
        content.detail.load()
        if (client.access.state.value.access.has(AppResource.HOME)) content.favorites.load()
    }
}
