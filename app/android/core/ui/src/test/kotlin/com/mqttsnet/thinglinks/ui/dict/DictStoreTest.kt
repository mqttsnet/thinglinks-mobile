package com.mqttsnet.thinglinks.ui.dict

import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.dict.DictItem
import com.mqttsnet.thinglinks.testing.ServerTest
import com.mqttsnet.thinglinks.ui.LoadState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DictStoreTest : ServerTest() {
    private val answers = mutableListOf<CompletableDeferred<List<DictItem>>>()
    private val store = DictStore { type ->
        assertEquals("level", type)
        CompletableDeferred<List<DictItem>>().also(answers::add).await()
    }

    /** 列表里几十行同时要，只请求一次 */
    @Test
    fun sharesOneRequest() = test {
        val loader = store.loader("level")
        repeat(20) { store.loader("level").loadIfIdle() }
        until("开始请求") { answers.size == 1 }
        delay(20)
        assertEquals(1, answers.size)
        answers[0].complete(listOf(DictItem("1", "一般")))
        assertEquals("一般", loader.value().single().text("zh-CN"))
        // 后来出现的行也不会先变回加载中
        store.loader("level").loadIfIdle()
        until("再次请求") { answers.size == 2 }
        assertIs<LoadState.Loaded<*>>(loader.state.value)
    }

    @Test
    fun retriesAfterFailure() = test {
        val loader = store.loader("level")
        loader.loadIfIdle()
        until("开始请求") { answers.size == 1 }
        answers[0].completeExceptionally(ApiException(ApiErrorKind.OFFLINE, "断网"))
        assertIs<LoadState.Failed>(loader.settled())
        loader.loadIfIdle()
        until("再次请求") { answers.size == 2 }
        answers[1].complete(emptyList())
        assertEquals(emptyList(), loader.value())
    }
}
