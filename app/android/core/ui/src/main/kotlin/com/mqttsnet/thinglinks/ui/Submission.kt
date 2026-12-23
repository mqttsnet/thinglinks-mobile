package com.mqttsnet.thinglinks.ui

import com.mqttsnet.thinglinks.core.network.ApiException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * 提交类操作。同一时间只进行一个，重复点击无效；失败的提示统一从 [errors] 发出，成功后从 [completed] 发出是哪个操作。
 *
 * @param onFailure 页面要单独处理的失败，返回 true 表示已经处理，不再提示
 */
class Submission(private val scope: CoroutineScope, private val onFailure: (ApiException) -> Boolean = { false }) {
    private val mutablePending = MutableStateFlow<Any?>(null)

    /** 正在进行的操作，null 表示空闲 */
    val pending = mutablePending.asStateFlow()

    private val messages = Channel<String>(Channel.CONFLATED)
    val errors = messages.receiveAsFlow()

    private val keys = Channel<Any>(Channel.CONFLATED)
    val completed = keys.receiveAsFlow()

    /** @param key 同一页有多个操作时，用来区分哪个按钮显示加载 */
    fun launch(key: Any = Unit, block: suspend () -> Unit) {
        if (!mutablePending.compareAndSet(null, key)) return
        scope.launch {
            try {
                block()
                keys.trySend(key)
            } catch (error: ApiException) {
                if (!onFailure(error)) messages.trySend(error.message)
            } finally {
                mutablePending.value = null
            }
        }
    }
}
