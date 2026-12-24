package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 页面的统一骨架：标题栏、页面背景、页边距、短提示，并避开键盘。列表可能很长时用 [ListScaffold]
 *
 * @param title 传 null 时不显示标题栏
 * @param onBack 传入后显示返回按钮
 * @param busy 操作不是由按钮触发时，用顶部进度条表示正在提交
 */
@Composable
fun ScreenScaffold(
    title: String?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    toast: TLToastState? = null,
    busy: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) = ScreenFrame(title?.let { { TitleText(it) } }, modifier.pane(title), onBack, toast, busy, actions) { ScreenColumn(content) }

/** 标题可以点开菜单时，自己写标题的内容 */
@Composable
fun ScreenScaffold(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    toast: TLToastState? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) = ScreenFrame(title, modifier, onBack = null, toast, busy = false, actions) { ScreenColumn(content) }

/** 换页面时系统不会提示，读屏靠它读出新页面的名称 */
internal fun Modifier.pane(title: String?) = if (title == null) this else semantics { paneTitle = title }

/** 标题栏只有一行。字号调大后放不下时缩小，最小是没有调过的字号，再放不下才省略 */
@Composable
internal fun TitleText(text: String) {
    val size = LocalTextStyle.current.fontSize
    val smallest = with(LocalDensity.current) { size.value.dp.toSp() }
    val fitting = if (smallest < size) TextAutoSize.StepBased(smallest, size, stepSize = 1.sp) else null
    Text(text, Modifier.semantics { heading() }, autoSize = fitting, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = TLSize.space4, vertical = TLSize.space3),
    verticalArrangement = Arrangement.spacedBy(TLSize.space3),
    content = content,
)

@Preview(fontScale = 2f)
@Composable
private fun ScreenScaffoldLargePreview() = TLTheme { ScreenScaffold("Choose an organization", onBack = {}) {} }

@Preview
@Composable
private fun ScreenScaffoldPreview() = TLTheme { ScreenScaffold("设备", onBack = {}) { TLCard { TLListRow("客厅", detail = "3 台设备") } } }
