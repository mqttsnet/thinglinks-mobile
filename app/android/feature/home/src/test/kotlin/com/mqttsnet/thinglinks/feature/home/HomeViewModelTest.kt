package com.mqttsnet.thinglinks.feature.home

import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.testing.MemoryPreferences
import com.mqttsnet.thinglinks.testing.ServerTest
import com.mqttsnet.thinglinks.ui.HomeSpaceStore
import com.mqttsnet.thinglinks.ui.LoadState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import kotlin.test.assertNull

/** 首页显示哪个空间，换空间和空间没了时怎么办 */
class HomeViewModelTest : ServerTest() {
    private fun space(id: String, name: String = "空间$id", devices: String = "[]") = """
        {"id":"$id","spaceName":"$name","memberType":2,"devices":$devices,
        "members":[{"userId":"1","nickName":"小禾","memberType":2},{"userId":"2","nickName":"阿泽","memberType":0}]}
    """

    private fun device(id: String) = """{"deviceIdentification":"$id","connectStatus":1}"""

    private fun homeStore(preferences: MemoryPreferences = MemoryPreferences()) = HomeSpaceStore(preferences, "1")

    @Test
    fun homeShowsOneSpace() = test {
        replies["GET /mobile/space"] = ok("""[{"id":"11","spaceName":"A"},{"id":"12","spaceName":"B"}]""")
        replies["GET /mobile/space/11"] = ok(space("11", devices = "[${device("d1")}]"))
        replies["GET /mobile/space/12"] = ok(space("12", devices = "[${device("d2")}]"))
        replies["GET /mobile/space/11/favorites"] = ok("[${device("d1")}]")
        replies["GET /mobile/space/12/favorites"] = 502 to "<html>"
        val client = client()
        val preferences = MemoryPreferences()
        val model = HomeViewModel(client, homeStore(preferences))
        model.spaces.load()
        assertEquals("11", model.spaces.value().current?.id)
        assertEquals("11", preferences.values["homeSpace.1"], "自动选的也记下来")
        val first = model.content.value!!
        assertEquals("d1", first.detail.value().devices.single().deviceIdentification)
        assertEquals("d1", first.favorites.value().single().deviceIdentification)

        model.select(model.spaces.value().all[1])
        val second = model.content.value!!
        assertNotSame(first, second, "换空间时整个换掉，不会露出上一个空间的设备")
        assertIs<LoadState.Loading>(second.detail.state.value)
        assertEquals("12", preferences.values["homeSpace.1"])
        assertEquals("d2", second.detail.value().devices.single().deviceIdentification)
        assertIs<LoadState.Failed>(second.favorites.settled())
        assertIs<LoadState.Loaded<*>>(second.detail.state.value, "常用设备失败不影响概览")
        // 只在这一块重试
        replies["GET /mobile/space/12/favorites"] = ok("[]")
        val before = count("GET /mobile/space/12 ")
        second.favorites.load()
        second.favorites.state.first { it is LoadState.Loaded }
        assertEquals(before, count("GET /mobile/space/12 "))

        // 重新打开 App，还是上次选的
        val again = HomeViewModel(client, homeStore(preferences))
        again.spaces.load()
        assertEquals("12", again.spaces.value().current?.id)
        // 选的空间被删了，回到第一个
        replies["GET /mobile/space"] = ok("""[{"id":"11","spaceName":"A"}]""")
        again.spaces.load()
        again.content.first { it?.id == "11" }
        assertEquals("11", preferences.values["homeSpace.1"])
        replies["GET /mobile/space"] = ok("[]")
        again.spaces.load()
        again.content.first { it == null }
        assertNull(again.spaces.value().current)
    }

    @Test
    fun homeReplacesSpaceThatIsGone() = test {
        val spaces = mutableListOf("11", "12")
        handlers["GET /mobile/space"] = { _, _ -> ok(spaces.joinToString(",", "[", "]") { """{"id":"$it","spaceName":"$it"}""" }) }
        handlers["GET /mobile/space/11"] = { _, _ ->
            spaces.remove("11")
            failure(100300001, "空间不存在")
        }
        replies["GET /mobile/space/12"] = ok(space("12"))
        val client = client()
        val model = HomeViewModel(client, homeStore())
        model.spaces.load()
        val gone = model.content.first { it != null }!!
        model.content.first { it?.id == "12" }
        assertIs<LoadState.Loading>(gone.detail.state.value, "换空间之前不显示错误")
        assertEquals("12", model.content.value!!.detail.value().id)

        // 列表里一直有它时，不能反复请求
        spaces.clear()
        spaces += "13"
        replies["GET /mobile/space/13"] = failure(100300001, "空间不存在")
        calls.clear()
        model.spaces.load()
        val stuck = model.content.first { it?.id == "13" }!!
        assertIs<LoadState.Failed>(stuck.detail.settled())
        delay(200)
        assertEquals(2, count("GET /mobile/space "))
    }

    @Test
    fun reloadKeepsContent() = test {
        replies["GET /mobile/space"] = ok("""[{"id":"11","spaceName":"示范园"}]""")
        val model = HomeViewModel(client(), HomeSpaceStore(MemoryPreferences(), "1"))
        model.spaces.load()
        model.spaces.settled()
        model.spaces.load()
        assertIs<LoadState.Loaded<*>>(model.spaces.state.value)
        delay(150)
        val offline = HomeViewModel(client(port = 1), HomeSpaceStore(MemoryPreferences(), "1"))
        offline.spaces.load()
        assertEquals(TLStateKind.Offline, assertIs<LoadState.Failed>(offline.spaces.settled()).kind)
    }
}
