package com.mqttsnet.thinglinks.app.support

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.compose.ui.text.TextLayoutResult
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResult.AccessibilityCheckResultType
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityViewCheckResult
import com.google.android.apps.common.testing.accessibility.framework.checks.DuplicateSpeakableTextCheck
import com.google.android.apps.common.testing.accessibility.framework.checks.TextContrastCheck
import com.google.android.apps.common.testing.accessibility.framework.integrations.espresso.AccessibilityValidator
import com.google.android.apps.common.testing.accessibility.framework.uielement.ViewHierarchyElement
import java.util.Locale

/** 逐页检查读屏和大字号。先把问题都记下来，最后一起报告 */
class PageAudit(private val rule: ComposeTestRule) {
    val problems = mutableSetOf<String>()
    private var page = ""

    init {
        // 系统的检查工具：名称、点击区域、对比度等。只在安卓 14 以上可用
        val validator = AccessibilityValidator().setRunChecksFromRootView(true).setCaptureScreenshots(true).setThrowExceptionFor(null)
        validator.addCheckListener { _, results ->
            // 点击时也会检查，那时页面可能正在切换
            if (page.isNotEmpty()) results.filter(::isProblem).forEach { report("${it.sourceCheckClass.simpleName}：${it.getMessage(Locale.ENGLISH)} ${it.element?.boundsInScreen}") }
        }
        rule.enableAccessibilityChecks(validator)
    }

    fun check(page: String) {
        this.page = page
        rule.waitForIdle()
        val nodes = rule.onAllNodes(isRoot()).fetchSemanticsNodes().flatMap(::flatten)
        nodes.forEach(::checkControl)
        if (nodes.none { SemanticsProperties.Heading in it.config }) report("没有标题，读屏不能按标题跳转")
        rule.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap(::flatten).forEach(::checkText)
        val roots = rule.onAllNodes(isRoot())
        roots.fetchSemanticsNodes().indices.forEach { roots[it].tryPerformAccessibilityChecks() }
        this.page = ""
    }

    private fun isProblem(result: AccessibilityViewCheckResult): Boolean {
        if (result.type !in SERIOUS) return false
        return when (result.accessibilityHierarchyCheck) {
            // 页面标题和主要按钮的文字本来就一样
            DuplicateSpeakableTextCheck::class.java -> false
            // 不能点的按钮不要求对比度
            TextContrastCheck::class.java -> !isDisabled(result.element)
            else -> true
        }
    }

    private tailrec fun isDisabled(element: ViewHierarchyElement?): Boolean = when {
        element == null -> false
        element.isEnabled == false -> true
        else -> isDisabled(element.parentView)
    }

    private fun checkControl(node: SemanticsNode) {
        val config = node.config
        val clickable = SemanticsActions.OnClick in config
        val role = config.getOrNull(SemanticsProperties.Role)
        if (!clickable && role == null) return
        val name = nameOf(node)
        if (name.isBlank()) report("没有读屏名称：${node.boundsInRoot}")
        val density = rule.density.density
        val bounds = node.touchBoundsInRoot
        if (clickable && minOf(bounds.width, bounds.height) / density < 47.5f && node.boundsInRoot.height > 0) report("点击区域小于 48：$name ${bounds.width / density} × ${bounds.height / density}")
        val hasState = SemanticsProperties.Selected in config || SemanticsProperties.ToggleableState in config
        if (role in STATEFUL && !hasState) report("没有读出选中状态：$name")
    }

    private fun checkText(node: SemanticsNode) {
        val layouts = mutableListOf<TextLayoutResult>()
        val read = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        if (read == true && layouts.any { it.didOverflowHeight || it.isLineEllipsized(it.lineCount - 1) }) report("文字显示不全：${nameOf(node)}")
    }

    private fun nameOf(node: SemanticsNode) = node.config.run {
        val texts = getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        (getOrNull(SemanticsProperties.ContentDescription).orEmpty() + texts + listOfNotNull(getOrNull(SemanticsProperties.EditableText)?.text)).joinToString("，")
    }

    private fun flatten(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::flatten)

    private fun report(problem: String) {
        problems += "$page：$problem"
    }

    private companion object {
        val SERIOUS = setOf(AccessibilityCheckResultType.ERROR, AccessibilityCheckResultType.WARNING)
        val STATEFUL = setOf(Role.RadioButton, Role.Tab, Role.Switch, Role.Checkbox)
    }
}
