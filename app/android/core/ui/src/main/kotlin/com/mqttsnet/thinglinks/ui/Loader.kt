package com.mqttsnet.thinglinks.ui

import com.mqttsnet.thinglinks.core.network.ApiException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 页面数据的加载。再次加载时先保留已有内容，并放弃上一次还没返回的请求 */
class Loader<T>(private val scope: CoroutineScope, private val fetch: suspend () -> T) {
    private val mutableState = MutableStateFlow<LoadState<T>>(LoadState.Loading)
    val state = mutableState.asStateFlow()
    private var job: Job? = null

    fun load() {
        job?.cancel()
        if (state.value is LoadState.Failed) mutableState.value = LoadState.Loading
        job = scope.launch {
            mutableState.value = try {
                LoadState.Loaded(fetch())
            } catch (error: ApiException) {
                LoadState.Failed(error)
            }
        }
    }

    /** 几处同时要同一份数据时用，正在加载的不打断 */
    fun loadIfIdle() {
        if (job?.isActive != true) load()
    }

    /** 操作的结果已经知道，直接显示，不用再请求一次 */
    fun show(value: T) {
        job?.cancel()
        mutableState.value = LoadState.Loaded(value)
    }

    /** 其他操作发现数据已经失效时使用 */
    fun fail(error: ApiException) {
        job?.cancel()
        mutableState.value = LoadState.Failed(error)
    }
}
