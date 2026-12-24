package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 和 [ScreenScaffold] 相同，内容是只绘制可见部分的列表，用在设备这类可能很多的地方 */
@Composable
fun ListScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    toast: TLToastState? = null,
    busy: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    content: LazyListScope.() -> Unit,
) = ScreenFrame({ TitleText(title) }, modifier.pane(title), onBack, toast, busy, actions) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = TLSize.space4, vertical = TLSize.space3),
        verticalArrangement = Arrangement.spacedBy(TLSize.space3),
        content = content,
    )
}

/** 列表里的加载、错误和重试 */
fun <T> LazyListScope.loadState(state: LoadState<T>, onRetry: () -> Unit, content: LazyListScope.(T) -> Unit) {
    if (state is LoadState.Loaded) content(state.value) else item { LoadStateContent(state, onRetry) {} }
}

@Preview
@Composable
private fun ListScaffoldPreview() = TLTheme {
    ListScaffold("设备", onBack = {}) { items(20) { DeviceCard("设备 $it", "温湿度传感器", ConnectStatus.ONLINE) } }
}
