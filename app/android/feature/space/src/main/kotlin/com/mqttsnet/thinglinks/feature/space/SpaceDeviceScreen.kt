package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.components.Confirmation
import com.mqttsnet.thinglinks.feature.space.components.ConfirmationDialog
import com.mqttsnet.thinglinks.feature.space.components.DeviceInfoCard
import com.mqttsnet.thinglinks.feature.space.components.FavoriteRow
import com.mqttsnet.thinglinks.feature.space.components.rememberCopy
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.DeviceCard
import com.mqttsnet.thinglinks.ui.Guarded
import com.mqttsnet.thinglinks.ui.GuardedButton
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.ListScaffold
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LocalAccess
import com.mqttsnet.thinglinks.ui.LocalMenus
import com.mqttsnet.thinglinks.ui.LockIcon
import com.mqttsnet.thinglinks.ui.ReloadEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SectionTitle
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.hasHome
import com.mqttsnet.thinglinks.ui.loadState
import com.mqttsnet.thinglinks.ui.rememberToast

/**
 * @param onOpenDevice 打开网关的子设备
 * @param onClosed 空间已经不存在，离开和它有关的页面
 */
@Composable
fun SpaceDeviceScreen(model: SpaceDeviceViewModel, onEdit: () -> Unit, onOpenDevice: (id: String) -> Unit, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.content.state.collectAsStateWithLifecycle()
    val children by model.children.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val closed by model.closed.collectAsStateWithLifecycle()
    val toast = rememberToast(model.submission)
    val copy = rememberCopy(toast)
    var confirmation by remember { mutableStateOf<Confirmation?>(null) }
    val access = LocalAccess.current
    val canFavorite = LocalMenus.current.hasHome
    // 查看子设备要有设备权限
    val showChildren = access.has(AppResource.DEVICE) && (state as? LoadState.Loaded)?.value?.device?.isGateway == true
    ReloadEffect(load = model.content::load)
    ReloadEffect(canFavorite) { if (canFavorite) model.favorites.load() }
    ReloadEffect(showChildren) { if (showChildren) model.children.load() }
    LaunchedEffect(closed) { if (closed) onBack() }

    ListScaffold(stringResource(R.string.space_device_title), onBack = onBack, toast = toast, busy = pending != null) {
        loadState(state, model.content::load) { content ->
            val device = content.device
            if (device == null) {
                item { TLStateView(TLStateKind.Empty, title = stringResource(R.string.space_device_gone)) }
                return@loadState
            }
            item { DeviceInfoCard(device, content.gateway, copy) }
            if (canFavorite || access.check(SpaceAction.EDIT, content.role) != Permission.HIDDEN) {
                item {
                    val favorites by model.favorites.state.collectAsStateWithLifecycle()
                    TLCard {
                        Guarded(SpaceAction.EDIT, content.role, onEdit) { reason, onClick -> EditRow(reason, onClick) }
                        if (canFavorite) FavoriteRow(favorites, device.deviceIdentification, toast, model.favorites::load, model::setFavorite)
                    }
                }
            }
            if (showChildren) {
                item { SectionTitle(stringResource(R.string.space_device_children)) }
                loadState(children, model.children::load) { devices ->
                    if (devices.isEmpty()) item { Hint(stringResource(R.string.space_device_children_empty)) }
                    items(devices, key = { it.deviceIdentification }) { child ->
                        DeviceCard(child.displayName, child.productName, child.connectStatus, onClick = { onOpenDevice(child.deviceIdentification) })
                    }
                }
            }
            item {
                if (device.followsGateway) return@item Hint(stringResource(R.string.space_device_follows_gateway))
                val action = stringResource(R.string.space_device_unbind)
                val message = stringResource(if (device.isGateway) R.string.space_device_unbind_confirm_gateway else R.string.space_device_unbind_confirm)
                val confirm = { confirmation = Confirmation(message, action, run = model::unbind) }
                GuardedButton(action, SpaceAction.UNBIND_DEVICE, content.role, confirm, Modifier.fillMaxWidth(), TLButtonVariant.Danger)
            }
        }
    }
    ConfirmationDialog(confirmation) { confirmation = null }
    SpaceGoneDialog(state, onClosed)
}

@Composable
private fun Hint(text: String) = Text(text, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium)

@Composable
private fun EditRow(reason: String?, onClick: () -> Unit) =
    TLListRow(stringResource(R.string.space_device_edit), onClick = onClick, leading = { IconBadge(TLIcons.Edit) }, trailing = { LockIcon(reason) })

@Preview
@Composable
private fun SpaceDevicePreview() = TLTheme {
    ScreenScaffold("设备", onBack = {}) {
        DeviceInfoCard(SpaceDevice("gateway-0001", "园区网关", "工业网关"), gateway = null) { _, _ -> }
        TLCard {
            EditRow(reason = null) {}
            FavoriteRow(LoadState.Loaded(emptyList()), "gateway-0001", rememberToastState(), {}, {})
        }
        Hint("还没有子设备")
    }
}
