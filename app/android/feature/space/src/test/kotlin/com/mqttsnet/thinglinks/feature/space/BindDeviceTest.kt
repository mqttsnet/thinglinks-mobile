package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.testing.ServerTest
import com.mqttsnet.thinglinks.ui.LoadState
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** 从企业设备里选，绑定时列表在变 */
class BindDeviceTest : ServerTest() {
    private suspend fun BindDeviceViewModel.items() = devices.value().state.value.items!!.map { it.deviceIdentification }

    @Test
    fun bindDevices() = test {
        val server = (1..45).map { "d$it" }.toMutableList()
        handlers["GET /mobile/space/11/bindable-devices"] = { query, _ ->
            val keyword = Regex("keyword=([^&]*)").find(query)?.groupValues?.get(1).orEmpty()
            val page = Regex("current=(\\d+)").find(query)!!.groupValues[1].toInt()
            val match = server.toList().filter { keyword in it }
            ok("""{"total":${match.size},"records":[${match.drop((page - 1) * 20).take(20).joinToString { """{"deviceIdentification":"$it"}""" }}]}""")
        }
        handlers["POST /mobile/space/11/devices"] = { _, body ->
            server.remove(Regex("d\\d+").find(body)!!.value)
            ok("true")
        }
        val model = BindDeviceViewModel(client(), "11")
        assertEquals(20, model.items().size)
        listOf("d1", "d2").forEach {
            model.bind(it)
            model.submission.idle()
        }
        assertEquals(setOf("d1", "d2"), model.bound.value)
        while (model.devices.value().state.value.hasMore) {
            val before = model.items()
            model.loadMore()
            model.loadMore()
            until("加载更多") { (model.devices.state.value as LoadState.Loaded).value.state.value.let { it.items!!.size > before.size || !it.hasMore } }
        }
        assertEquals((1..45).map { "d$it" }.toSet(), model.items().toSet(), "中途绑定过，也不漏")
        assertEquals(45, model.items().size, "没有重复")
        // 搜索：只发最后一次，结果整个换掉
        calls.clear()
        val old = model.devices.value()
        model.search("d4")
        model.search("d45")
        assertSame(old, model.devices.value(), "结果回来之前还显示原来的")
        model.devices.state.first { (it as? LoadState.Loaded)?.value !== old }
        assertEquals(1, calls.size)
        assertEquals(listOf("d45"), model.items())
        model.bind("d45")
        model.submission.idle()
        assertTrue("d45" in model.bound.value && model.items() == listOf("d45"), "留在列表里，显示已绑定")
        // 加载更多失败，原来的内容还在，可以重试
        val found = model.devices.value()
        model.search("")
        model.devices.state.first { (it as? LoadState.Loaded)?.value !== found }
        val works = handlers.remove("GET /mobile/space/11/bindable-devices")!!
        replies["GET /mobile/space/11/bindable-devices"] = failure(500, "系统繁忙")
        model.loadMore()
        model.devices.value().state.first { it.moreError != null }
        assertEquals(20, model.items().size)
        handlers["GET /mobile/space/11/bindable-devices"] = works
        model.loadMore()
        assertEquals(40, model.devices.value().state.first { !it.loadingMore && it.items!!.size > 20 }.items!!.size)
        // 第一页失败，整页显示错误
        replies["GET /mobile/space/11/bindable-devices"] = failure(500, "系统繁忙")
        handlers.remove("GET /mobile/space/11/bindable-devices")
        model.search("x")
        assertEquals("系统繁忙", assertIs<LoadState.Failed>(model.devices.state.first { it is LoadState.Failed }).error.message)
        // 空间没了
        replies["POST /mobile/space/11/devices"] = failure(100300001, "空间不存在")
        handlers.remove("POST /mobile/space/11/devices")
        model.bind("d9")
        model.submission.idle()
        assertEquals(SpaceError.GONE, assertIs<LoadState.Failed>(model.devices.state.value).error.spaceError)
    }

    /** 搜索还没返回时绑定成功，搜索结果照常显示，刚绑定的显示“已绑定” */
    @Test
    fun bindingWhileSearching() = test {
        handlers["GET /mobile/space/11/bindable-devices"] = { query, _ ->
            val searching = "keyword=x" in query
            if (searching) Thread.sleep(200)
            ok("""{"total":2,"records":[{"deviceIdentification":"${if (searching) "x1" else "d1"}"},{"deviceIdentification":"xd"}]}""")
        }
        val model = BindDeviceViewModel(client(), "11")
        assertEquals(listOf("d1", "xd"), model.items())
        val old = model.devices.value()
        model.search("x")
        until("开始搜索") { calls.any { "keyword=x" in it } }
        model.bind("xd")
        model.submission.idle()
        model.devices.state.first { (it as? LoadState.Loaded)?.value !== old }
        assertEquals(listOf("x1", "xd"), model.items())
        assertEquals(setOf("xd"), model.bound.value)
    }
}
