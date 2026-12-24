package com.mqttsnet.thinglinks.app.support

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.mqttsnet.thinglinks.app.MainActivity
import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.strings.R

/** 按文案的键操作界面。文案改了不用改测试，两种语言走同一套步骤 */
class AppRobot(private val rule: ComposeTestRule) {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app = instrumentation.targetContext.applicationContext as TestApplication

    /** 收到的请求，例如 `GET /mobile/space en-US`，最后是界面语言 */
    val requests: List<String> get() = app.platform.requests

    /** 是不是深色，字号放大多少 */
    val appearance: Pair<Boolean, Float>
        get() = app.resources.configuration.run { (uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES) to fontScale }

    /** 打开应用。不用系统的 ActivityScenario：它靠 intent 认界面，而 MainActivity 会换掉 intent */
    fun launch(language: AppLanguage) {
        app.languages.choose(language, activity = null)
        instrumentation.startActivitySync(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** 和旋转屏幕一样，重建界面 */
    fun recreate() = instrumentation.runOnMainSync {
        ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).forEach(Activity::recreate)
    }

    fun text(@StringRes id: Int, vararg arguments: Any): String = app.languages.localized().getString(id, *arguments)

    /** 同意协议，填手机号，走到输入验证码 */
    fun requestCode() {
        tap(R.string.privacy_agree)
        type("13800000000")
        tap(R.string.auth_code_send)
        waitFor(text(R.string.auth_code_label))
    }

    /** 填满后自动提交 */
    fun enterCode() = type(MockPlatform.CODE)

    fun joinTenant() {
        tap(R.string.tenant_join_title)
        tap(MockPlatform.TENANT)
        tap(R.string.tenant_join_action)
    }

    fun enterHome() {
        requestCode()
        enterCode()
        joinTenant()
        waitFor(MockPlatform.SENSOR_NAME)
    }

    fun tap(@StringRes id: Int) = tap(text(id))

    /** @param label 按钮上的文字，或者图标按钮的读屏名称 */
    fun tap(label: String) {
        val button = hasClickAction() and named(label)
        waitFor(label, button)
        val node = rule.onAllNodes(button).onFirst()
        if (rule.onAllNodes(button and hasAnyAncestor(hasScrollAction())).fetchSemanticsNodes().isNotEmpty()) node.performScrollTo()
        node.performClick()
    }

    fun type(content: String) {
        waitFor("输入框", hasSetTextAction())
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(content)
    }

    fun back() = tap(R.string.common_back)

    fun waitFor(label: String) = waitFor(label, named(label))

    /** 换语言时界面会重建，中间有一会儿什么都没有 */
    private fun waitFor(what: String, matcher: SemanticsMatcher) = rule.waitUntil("没有出现：$what", TIMEOUT) {
        exists(matcher) || rule.onAllNodes(hasScrollToNodeAction()).run {
            // 长列表只有滚动到了才有
            fetchSemanticsNodes(atLeastOneRootRequired = false).indices.any { runCatching { get(it).performScrollToNode(matcher) }.isSuccess }
        }
    }

    private fun exists(matcher: SemanticsMatcher) = rule.onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()

    private fun named(label: String) = hasText(label) or hasContentDescription(label)

    private companion object {
        const val TIMEOUT = 15_000L
    }
}
