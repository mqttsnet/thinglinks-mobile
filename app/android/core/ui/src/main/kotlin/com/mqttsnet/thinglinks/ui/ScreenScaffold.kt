package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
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
) = ScreenFrame(title?.let { { TitleText(it) } }, modifier, onBack, toast, busy, actions) { ScreenColumn(content) }

/** 标题可以点开菜单时，自己写标题的内容 */
@Composable
fun ScreenScaffold(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    toast: TLToastState? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) = ScreenFrame(title, modifier, onBack = null, toast, busy = false, actions) { ScreenColumn(content) }

@Composable
internal fun TitleText(text: String) = Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = TLSize.space4, vertical = TLSize.space3),
    verticalArrangement = Arrangement.spacedBy(TLSize.space3),
    content = content,
)

@Preview
@Composable
private fun ScreenScaffoldPreview() = TLTheme { ScreenScaffold("设备", onBack = {}) { TLCard { TLListRow("客厅", detail = "3 台设备") } } }
