package com.mqttsnet.thinglinks.app

import android.Manifest
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.mqttsnet.thinglinks.app.support.AppRobot
import com.mqttsnet.thinglinks.app.support.MockPlatform
import com.mqttsnet.thinglinks.app.support.PageAudit
import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.strings.R
import org.junit.After
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 走遍主要页面，检查读屏名称、点击区域、状态、对比度，以及最大字号时文字能不能显示全 */
class AccessibilityTest {
    @get:Rule
    val rule = createEmptyComposeRule()
    private val robot = AppRobot(rule)
    private val audit = PageAudit(rule)

    @Test
    fun chinese() = walk(AppLanguage.CHINESE)

    @Test
    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.Q)
    fun englishInDark() {
        shell("cmd uimode night yes")
        walk(AppLanguage.ENGLISH, dark = true)
    }

    @Test
    fun englishAtLargestFont() {
        shell("settings put system font_scale 2.0")
        walk(AppLanguage.ENGLISH, fontScale = 2f)
    }

    @After
    fun restore() {
        shell("settings put system font_scale 1.0")
        shell("cmd uimode night no")
    }

    private fun walk(language: AppLanguage, dark: Boolean = false, fontScale: Float = 1f) {
        shell("pm grant ${BuildConfig.APPLICATION_ID} ${Manifest.permission.CAMERA}")
        robot.launch(language)
        robot.waitFor(robot.text(R.string.privacy_agree))
        // 外观没有生效的话，查了也白查
        assertEquals(dark to fontScale, robot.appearance)
        audit.check("隐私")
        robot.requestCode()
        audit.check("验证码")
        robot.enterCode()
        robot.waitFor(robot.text(R.string.tenant_none_title))
        audit.check("没有企业")
        robot.joinTenant()
        robot.waitFor(MockPlatform.SENSOR_NAME)
        home()
        space()
        me()
        assertTrue(audit.problems.isEmpty(), audit.problems.joinToString("\n", prefix = "\n"))
    }

    private fun home() {
        audit.check("首页")
        open(R.string.common_edit, "编辑常用设备")
        robot.back()
        robot.tap(MockPlatform.GATEWAY_NAME)
        robot.waitFor(robot.text(R.string.space_device_children))
        audit.check("设备")
        open(R.string.space_device_edit, "设备名称和房间")
        robot.back()
        robot.back()
        for ((item, page) in listOf(R.string.space_join_title to "输入邀请码", R.string.scan_title to "扫一扫")) {
            open(R.string.home_add, "添加菜单")
            open(item, page)
            robot.back()
        }
        open(R.string.tab_device, "设备列表")
        open(R.string.tab_alarm, "告警列表")
    }

    private fun space() {
        open(R.string.tab_me, "我的")
        open(R.string.me_spaces, "空间列表")
        open(R.string.space_create_title, "创建空间")
        robot.back()
        robot.tap(MockPlatform.SPACE_NAME)
        robot.waitFor(robot.text(R.string.space_detail_rooms))
        audit.check("空间详情")
        open(R.string.space_detail_more, "更多操作")
        open(R.string.space_transfer_title, "转让空间")
        robot.tap(R.string.common_close)
        robot.tap(robot.text(R.string.space_detail_member_count, 3))
        audit.check("成员")
        open(R.string.space_invite_title, "邀请成员")
        robot.tap(R.string.space_invite_create)
        robot.waitFor(robot.text(R.string.space_invite_copy_code))
        audit.check("邀请二维码")
        robot.back()
        robot.back()
        open(R.string.room_manage, "管理房间")
        open(R.string.room_create, "新建房间")
        robot.tap(R.string.common_close)
        robot.back()
        open(R.string.space_bind_title, "绑定设备")
        robot.back()
        robot.back()
        robot.back()
    }

    private fun me() {
        open(R.string.me_language, "语言")
        robot.tap(R.string.common_close)
        robot.tap(robot.text(R.string.me_tenant))
        robot.waitFor(robot.text(R.string.tenant_list_join_other))
        audit.check("我的企业")
        open(R.string.tenant_list_join_other, "选择企业")
        robot.back()
        robot.back()
        open(R.string.about_title, "关于")
        open(R.string.about_licenses, "开源许可")
        robot.tap("Ktor Client")
        audit.check("协议全文")
        robot.back()
        robot.back()
        robot.back()
        open(R.string.auth_sign_out, "退出登录")
    }

    private fun open(item: Int, page: String) {
        robot.tap(item)
        audit.check(page)
    }

    /** 要读完输出，命令才算执行完 */
    private fun shell(command: String) = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command).let {
        ParcelFileDescriptor.AutoCloseInputStream(it).use { output -> output.readBytes() }
    }
}
