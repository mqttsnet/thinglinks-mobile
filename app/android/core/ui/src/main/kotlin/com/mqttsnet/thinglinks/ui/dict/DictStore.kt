package com.mqttsnet.thinglinks.ui.dict

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.feature.dict.DictItem
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.ReloadEffect

/**
 * 当前企业取过的字典，由 [DictTag] 和 [DictPicker] 使用。
 * 列表里几十行用同一种字典时只取一次，滚动出来的行也不会先显示原值再变成名称
 */
class DictStore(private val fetch: suspend (type: String) -> List<DictItem>) : ViewModel() {
    private val loaders = mutableMapOf<String, Loader<List<DictItem>>>()

    fun loader(type: String): Loader<List<DictItem>> = loaders.getOrPut(type) { Loader(viewModelScope) { fetch(type) } }
}

/** 由进入企业后的根页面提供 */
val LocalDicts = staticCompositionLocalOf { DictStore { emptyList() } }

/** 取一种字典，断网恢复后再取一次。每次出现都可以调用，共享逻辑里半小时内取过的不会再请求 */
@Composable
internal fun dictState(type: String): LoadState<List<DictItem>> {
    val loader = LocalDicts.current.loader(type)
    val state by loader.state.collectAsStateWithLifecycle()
    ReloadEffect(loader, loader::loadIfIdle)
    return state
}
