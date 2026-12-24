package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.testing.MemoryPreferences
import com.mqttsnet.thinglinks.testing.ServerTest
import com.mqttsnet.thinglinks.ui.HomeSpaceStore
import com.mqttsnet.thinglinks.ui.LoadState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** 空间详情、成员和修改空间 */
class SpaceDetailTest : ServerTest() {
    private fun homeStore(preferences: MemoryPreferences = MemoryPreferences()) = HomeSpaceStore(preferences, "1")

    @Test
    fun showOnHomeAndTransfer() = test {
        replies["GET /mobile/space/11"] = ok(spaceJson())
        replies["GET /mobile/space"] = ok("""[{"id":"12","spaceName":"B"},{"id":"11","spaceName":"A"}]""")
        replies["GET /oauth/anyone/getUserInfoById"] = ok("""{"id":"1"}""")
        val client = client()
        val preferences = MemoryPreferences()
        val list = SpaceListViewModel(client, homeStore(preferences))
        list.spaces.load()
        assertEquals("12", list.spaces.value().homeId, "没有记录时首页显示第一个")
        val model = SpaceDetailViewModel(client, homeStore(preferences), "11")
        model.detail.load()
        model.detail.settled()
        assertFalse(model.onHome.value)
        model.showOnHome()
        assertTrue(model.onHome.value && SpaceDetailViewModel(client, homeStore(preferences), "11").onHome.value)
        list.spaces.load()
        list.spaces.state.first { (it as? LoadState.Loaded)?.value?.homeId == "11" }

        replies["GET /mobile/space/11"] = ok(spaceJson(role = 1))
        model.transfer("2")
        assertEquals(SpaceDetailViewModel.TRANSFER, model.submission.completed.first())
        assertContains(calls.first { it.startsWith("POST /mobile/space/11/transfer") }, """{"userId":"2"}""")
        model.detail.state.first { (it as? LoadState.Loaded)?.value?.space?.role == SpaceRole.ADMIN }
    }

    @Test
    fun membersAndInvitations() = test {
        replies["GET /mobile/space/11"] = ok(spaceJson())
        replies["GET /oauth/anyone/getUserInfoById"] = ok("""{"id":"1"}""")
        replies["GET /mobile/space/11/invitations"] = ok("""[{"id":"9","inviterNickName":"小禾","expireTime":"2026-12-23 20:00:00","memberType":0}]""")
        val model = SpaceMembersViewModel(client(), "11")
        model.content.load()
        model.content.settled()
        assertEquals(0, calls.count { "invitations" in it }, "由页面确认身份后才加载")
        model.invitations.load()
        assertEquals(SpaceRole.MEMBER, model.invitations.value().single().role)
        replies["GET /mobile/space/11/invitations"] = ok("[]")
        model.revoke("9")
        assertEquals(SpaceMembersViewModel.REVOKE, model.submission.completed.first())
        assertEquals(1, count("DELETE /mobile/space/11/invitations/9"))
        model.invitations.state.first { (it as? LoadState.Loaded)?.value?.isEmpty() == true }
    }

    @Test
    fun spaceErrors() = test {
        replies["GET /mobile/space/11"] = ok(spaceJson())
        replies["GET /oauth/anyone/getUserInfoById"] = ok("""{"id":"1"}""")
        val model = SpaceMembersViewModel(client(), "11")
        model.content.load()
        assertEquals("1", model.content.value().myId)
        // 身份不够：提示并重新加载详情
        replies["DELETE /mobile/space/11/members/2"] = failure(100300002, "需要空间管理员")
        model.removeMember("2")
        assertEquals("需要空间管理员", model.submission.errors.first())
        delay(200)
        assertEquals(2, calls.count { it.startsWith("GET /mobile/space/11") })
        assertEquals(1, calls.count { "getUserInfoById" in it })
        // 空间没了：不弹提示，改为失败状态，由弹窗说明
        replies["DELETE /mobile/space/11"] = failure(100300001, "空间不存在")
        val space = SpaceDetailViewModel(client(), HomeSpaceStore(MemoryPreferences(), "1"), "11")
        space.delete()
        space.submission.idle()
        val failed = assertIs<LoadState.Failed>(space.detail.state.value)
        assertEquals(SpaceError.GONE, failed.error.spaceError)
        assertFalse(space.closed.value)
        assertNull(withTimeoutOrNull(100) { space.submission.errors.first() })
        replies["DELETE /mobile/space/11"] = ok("true")
        space.delete()
        space.submission.idle()
        assertTrue(space.closed.value)
    }

    @Test
    fun formDoesNotOverwriteEdits() = test {
        replies["GET /mobile/space/11"] = ok(spaceJson())
        val model = SpaceFormViewModel(client(), "11")
        model.original.settled()
        assertEquals(SpaceForm("示范园", "一号路"), model.form.value)
        assertFalse(model.changed(model.form.value))
        model.change(model.form.value!!.copy(name = " "))
        model.save()
        assertTrue(model.form.value!!.nameMissing)
        model.change(model.form.value!!.copy(name = "新名字"))
        replies["PUT /mobile/space/11"] = failure(100300002, "需要空间管理员")
        model.save()
        model.submission.errors.first()
        delay(200)
        assertEquals("新名字", model.form.value!!.name)
        assertTrue(model.changed(model.form.value), "没有保存成功")
        replies["PUT /mobile/space/11"] = ok("true")
        model.save()
        model.submission.idle()
        assertEquals("11", model.saved.value)
        assertFalse(model.changed(model.form.value), "保存后不再提醒")
        val create = SpaceFormViewModel(client(), null)
        assertIs<LoadState.Loaded<*>>(create.original.settled())
        assertEquals(SpaceForm(), create.form.value)
        replies["POST /mobile/space"] = ok("\"12\"")
        create.change(SpaceForm("新空间"))
        create.save()
        create.submission.idle()
        assertEquals("12", create.saved.value)
    }
}
