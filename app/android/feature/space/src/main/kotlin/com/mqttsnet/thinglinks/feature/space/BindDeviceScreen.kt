package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.component.TLTag
import com.mqttsnet.thinglinks.designsystem.component.TLTagTone
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.ListScaffold
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.RecoverEffect
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.TipCard
import com.mqttsnet.thinglinks.ui.loadState
import com.mqttsnet.thinglinks.ui.recover
import com.mqttsnet.thinglinks.ui.rememberNotice

/** @param onClosed 空间已经不存在，离开和它有关的页面 */
@Composable
fun BindDeviceScreen(model: BindDeviceViewModel, onClosed: () -> Unit, onBack: () -> Unit) {
    val keyword by model.keyword.collectAsStateWithLifecycle()
    val state by model.devices.state.collectAsStateWithLifecycle()
    val bound by model.bound.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val pager = (state as? LoadState.Loaded)?.value
    // 换了一份列表就重新收集，否则会先画一帧上一份的内容
    val page = pager?.let { key(it) { it.state.collectAsStateWithLifecycle().value } }
    RecoverEffect {
        model.devices.recover()
        if (page?.moreError?.kind == ApiErrorKind.OFFLINE) model.loadMore()
    }
    ListScaffold(stringResource(UiR.string.space_bind_title), onBack = onBack, notice = rememberNotice(model.submission)) {
        item(key = "search") { TLTextField(stringResource(R.string.space_bind_search), keyword, model::search) }
        item(key = "hint") { TipCard(stringResource(R.string.space_bind_hint)) }
        loadState(state, model.devices::load) {
            val devices = page?.items.orEmpty()
            if (devices.isEmpty()) item { TLStateView(TLStateKind.Empty, title = stringResource(R.string.space_bind_empty)) }
            bindItems(devices, bound, pending, model::bind)
            // 滚动到底部时才会出现，出现就加载下一页
            if (page?.hasMore == true) item(key = "more") { LoadMore(pager to devices.size, page.moreError?.message, model::loadMore) }
        }
    }
    SpaceGoneDialog(state, onClosed)
}

private fun LazyListScope.bindItems(devices: List<BindableDevice>, bound: Set<String>, pending: Any?, onBind: (device: String) -> Unit) = items(devices, key = { "device ${it.deviceIdentification}" }) { device ->
    TLCard {
        TLListRow(
            device.displayName,
            detail = listOfNotNull(device.productName?.ifBlank { null }, device.deviceIdentification).joinToString(" · "),
            leading = { IconBadge(if (device.isGateway) TLIcons.Gateway else TLIcons.Chip) },
            trailing = {
                if (device.deviceIdentification in bound) {
                    TLTag(stringResource(R.string.space_bind_done), tone = TLTagTone.Ok)
                } else {
                    TLButton(
                        stringResource(R.string.space_bind_action),
                        { onBind(device.deviceIdentification) },
                        variant = TLButtonVariant.Secondary,
                        enabled = pending == null || pending == device.deviceIdentification,
                        loading = pending == device.deviceIdentification,
                    )
                }
            },
        )
    }
}

/** @param loaded 变了说明上一页已经接上，还能看到这里就接着加载 */
@Composable
private fun LoadMore(loaded: Any, error: String?, onLoad: () -> Unit) {
    LaunchedEffect(loaded) { onLoad() }
    if (error == null) {
        TLStateView(TLStateKind.Loading)
    } else {
        TLStateView(TLStateKind.Error, message = error, action = stringResource(UiR.string.common_retry), onAction = onLoad)
    }
}

@Preview
@Composable
private fun BindItemsPreview() = TLTheme {
    ListScaffold("绑定企业设备") {
        bindItems(listOf(BindableDevice("sensor-0001", "温湿度", "温湿度传感器"), BindableDevice("sensor-0002")), bound = setOf("sensor-0001"), null) {}
    }
}
