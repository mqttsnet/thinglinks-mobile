package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 页面的统一骨架：标题栏、页面背景、页边距、短提示，并避开键盘
 *
 * @param title 传 null 时不显示标题栏
 * @param onBack 传入后显示返回按钮
 * @param busy 操作不是由按钮触发时，用顶部进度条表示正在提交
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenScaffold(
    title: String?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    notice: Notice? = null,
    busy: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        modifier.imePadding(),
        topBar = {
            if (title != null) {
                TopAppBar(
                    title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = {
                        if (onBack != null) {
                            IconButton(onBack) { Icon(painterResource(TLIcons.ChevronLeft), contentDescription = stringResource(R.string.common_back)) }
                        }
                    },
                    actions = actions,
                )
            }
        },
        snackbarHost = { if (notice != null) SnackbarHost(notice.host) },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = TLSize.space4, vertical = TLSize.space3),
                verticalArrangement = Arrangement.spacedBy(TLSize.space3),
                content = content,
            )
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
}

@Preview
@Composable
private fun ScreenScaffoldPreview() = TLTheme { ScreenScaffold("设备", onBack = {}) { TLCard { TLListRow("客厅", detail = "3 台设备") } } }
