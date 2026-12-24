package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.testing.ServerTest
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** 空间里的设备：常用、解绑、改名称和房间 */
class SpaceDeviceTest : ServerTest() {
    @Test
    fun deviceFavoriteUsesLatest() = test {
        replies["GET /mobile/space/11"] =
            ok(spaceJson(devices = "[${deviceJson("g1", ""","deviceName":"网关","deviceAlias":"园区网关","nodeType":1""")},${deviceJson("d1", ""","gatewayIdentification":"g1","followsGateway":true""")}]"))
        replies["GET /mobile/space/11/favorites"] = ok("[]")
        val model = SpaceDeviceViewModel(client(), "11", "d1")
        model.content.load()
        model.favorites.load()
        model.favorites.settled()
        assertEquals("园区网关", model.content.value().gateway)
        assertTrue(model.content.value().device!!.followsGateway)
        // 期间在另一台手机上加了 x
        replies["GET /mobile/space/11/favorites"] = ok("[${deviceJson("x")}]")
        model.setFavorite(true)
        model.submission.idle()
        assertEquals("""PUT /mobile/space/11/favorites {"deviceIdentifications":["x","d1"]}""", calls.last())
        assertEquals(listOf("x", "d1"), model.favorites.value())
        replies["GET /mobile/space/11/favorites"] = ok("[${deviceJson("d1")},${deviceJson("x")}]")
        model.setFavorite(true)
        model.submission.idle()
        assertContains(calls.last(), """["d1","x"]""", message = "已经在里面时不改变顺序")
        model.setFavorite(false)
        model.submission.idle()
        assertContains(calls.last(), """["x"]""")
        // 解绑
        replies["DELETE /mobile/space/11/devices/d1"] = failure(100300002, "需要空间管理员")
        model.unbind()
        assertEquals("需要空间管理员", model.submission.errors.first())
        assertFalse(model.closed.value)
        replies["DELETE /mobile/space/11/devices/d1"] = ok("true")
        model.submission.idle()
        model.unbind()
        model.submission.idle()
        assertTrue(model.closed.value)
        val gone = SpaceDeviceViewModel(client(), "11", "不在了")
        gone.content.load()
        assertNull(gone.content.value().device)
    }

    @Test
    fun editDevice() = test {
        replies["GET /mobile/space/11"] = ok(spaceJson(rooms = ROOMS, devices = "[${deviceJson("a/b", ""","deviceAlias":"水泵","roomId":"r2"""")},${deviceJson("d2", ""","roomId":"已删除"""")}]"))
        val model = SpaceDeviceFormViewModel(client(), "11", "a/b")
        assertEquals(3, model.rooms.value().size)
        assertEquals(SpaceDeviceForm("水泵", "r2"), model.form.value)
        // 只改名称，房间也要传原来的值
        model.change(model.form.value!!.copy(alias = ""))
        model.save()
        model.submission.idle()
        assertEquals("""PUT /mobile/space/11/devices/a/b {"deviceAlias":"","roomId":"r2"}""", calls.last())
        assertTrue(model.saved.value)
        val other = SpaceDeviceFormViewModel(client(), "11", "d2")
        other.rooms.settled()
        assertEquals(SpaceDeviceForm("", null), other.form.value)
        other.save()
        other.submission.idle()
        assertContains(calls.last(), """"roomId":null""")
    }
}
