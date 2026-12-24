package com.mqttsnet.thinglinks.core.data

import com.mqttsnet.thinglinks.core.network.ApiException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

public data class Page<out T : Any>(val items: List<T>, val hasMore: Boolean)

/**
 * @property items 还没加载过时为 null，和“没有内容”区分
 * @property error 第一页加载失败的原因。已有内容时刷新失败也在这里，内容保留
 * @property moreError 加载更多失败的原因，可以再试一次
 */
public data class PagerState<out T : Any>(
    val items: List<T>? = null,
    val hasMore: Boolean = false,
    val refreshing: Boolean = false,
    val loadingMore: Boolean = false,
    val error: ApiException? = null,
    val moreError: ApiException? = null,
)

/**
 * 分页列表。规则由 contracts/cases/paging.json 约束。
 *
 * @param key 用来去掉重复的
 * @param fetch 取第几页，从 1 开始
 */
public class Pager<T : Any>(private val pageSize: Int, private val key: (T) -> String, private val fetch: suspend (page: Int) -> Page<T>) {
    private val mutableState = MutableStateFlow(PagerState<T>())
    public val state: StateFlow<PagerState<T>> = mutableState.asStateFlow()
    private var gone = emptySet<String>()

    /** 每次刷新加一，之前没返回的请求作废 */
    private var version = 0

    /** 重新从第一页加载，期间保留原来的内容 */
    @Throws(CancellationException::class)
    public suspend fun refresh() {
        val current = ++version
        val before = gone
        mutableState.value = state.value.copy(refreshing = true, loadingMore = false, error = null, moreError = null)
        try {
            val page = fetch(1)
            if (current != version) return
            // 等待期间才消失的，这一页里可能还有，要继续记着
            gone = gone - before
            mutableState.value = PagerState(page.items.distinctBy(key), page.hasMore)
        } catch (error: ApiException) {
            if (current == version) mutableState.value = state.value.copy(refreshing = false, error = error)
        } finally {
            // 中途取消时，不能一直停在加载中
            if (current == version && state.value.refreshing) mutableState.value = state.value.copy(refreshing = false)
        }
    }

    @Throws(CancellationException::class)
    public suspend fun loadMore() {
        val before = state.value
        val items = before.items ?: return
        if (!before.hasMore || before.loadingMore || before.refreshing) return
        val current = version
        mutableState.value = before.copy(loadingMore = true, moreError = null)
        try {
            // 从服务端列表里消失的，后面的会往前补，所以按剩下的数量算下一页，否则会漏
            var number = items.count { key(it) !in gone } / pageSize + 1
            val known = items.map(key).toSet()
            while (true) {
                val page = fetch(number++)
                if (current != version) return
                val added = page.items.filter { key(it) !in known }.distinctBy(key)
                // 这一页可能都显示过了，继续往后找
                if (added.isEmpty() && page.hasMore) continue
                mutableState.value = state.value.copy(items = items + added, hasMore = page.hasMore, loadingMore = false)
                return
            }
        } catch (error: ApiException) {
            if (current == version) mutableState.value = state.value.copy(loadingMore = false, moreError = error)
        } finally {
            if (current == version && state.value.loadingMore) mutableState.value = state.value.copy(loadingMore = false)
        }
    }

    /** 这一项在服务端的列表里没有了，但界面上还留着，例如显示“已绑定” */
    public fun markGone(key: String) {
        gone = gone + key
    }
}
