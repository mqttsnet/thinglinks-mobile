package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.DeviceCard
import com.mqttsnet.thinglinks.ui.ListScaffold
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.loadState

/** 房间里的设备。房间已经被删除时为 null */
class RoomViewModel(client: ThingLinks, id: String, roomId: String) : ViewModel() {
    val room = Loader(viewModelScope) { client.spaces.detail(id).deviceGroups().find { it.room?.id == roomId } }
}

/** @param onClosed 空间已经不存在，离开和它有关的页面 */
@Composable
fun RoomScreen(model: RoomViewModel, onOpenDevice: (id: String) -> Unit, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.room.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { model.room.load() }
    ListScaffold((state as? LoadState.Loaded)?.value?.room?.roomName.orEmpty(), onBack = onBack) {
        loadState(state, model.room::load) { roomItems(it?.devices.orEmpty(), onOpenDevice) }
    }
    SpaceGoneDialog(state, onClosed)
}

private fun LazyListScope.roomItems(devices: List<SpaceDevice>, onOpen: (id: String) -> Unit) {
    if (devices.isEmpty()) item { TLStateView(TLStateKind.Empty, title = stringResource(R.string.room_devices_empty)) }
    items(devices, key = { it.deviceIdentification }) { device ->
        DeviceCard(device.displayName, device.productName, device.connectStatus, onClick = { onOpen(device.deviceIdentification) })
    }
}

@Preview
@Composable
private fun RoomPreview() = TLTheme { ListScaffold("一号温室", onBack = {}) { roomItems(listOf(SpaceDevice("d1", "温湿度", "温湿度传感器")), {}) } }
