package com.mqttsnet.thinglinks.app

import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import com.mqttsnet.thinglinks.app.support.AppRobot
import com.mqttsnet.thinglinks.app.support.MockPlatform
import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.strings.R
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 最主要的一条路：启动 → 同意 → 登录 → 选择企业 → 首页 */
class SmokeTest {
    @get:Rule
    val rule = createEmptyComposeRule()
    private val robot = AppRobot(rule)

    @Test
    fun firstLaunchToHome() {
        robot.launch(AppLanguage.CHINESE)
        robot.waitFor(robot.text(R.string.privacy_agree))
        assertEquals(emptyList(), robot.requests, "同意之前不能发请求")
        robot.enterHome()
        robot.recreate()
        robot.waitFor(MockPlatform.SENSOR_NAME)
    }

    @Test
    fun switchLanguage() {
        robot.launch(AppLanguage.CHINESE)
        robot.enterHome()
        assertTrue(robot.requests.all { it.endsWith("zh-CN") })
        robot.tap(R.string.tab_me)
        robot.tap(R.string.me_language)
        robot.tap("English")
        robot.waitFor("Sign out")
        robot.tap("Home")
        robot.waitFor("Favorite devices")
        assertTrue(robot.requests.last().endsWith("en-US"))
        robot.recreate()
        robot.waitFor("Favorite devices")
    }
}
