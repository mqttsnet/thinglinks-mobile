package com.mqttsnet.thinglinks.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeleton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeletonShape
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.home.R
import com.mqttsnet.thinglinks.feature.space.SpaceDevice
import com.mqttsnet.thinglinks.ui.DeviceTile
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.SectionTitle
import com.mqttsnet.thinglinks.ui.TileGrid
import com.mqttsnet.thinglinks.ui.TipCard

/** 常用设备。它和概览分开加载，失败时只在这一块显示重试 */
@Composable
internal fun FavoriteSection(state: LoadState<List<SpaceDevice>>, onRetry: () -> Unit, onEdit: () -> Unit, onOpen: (device: String) -> Unit) =
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space2)) {
        val chosen = (state as? LoadState.Loaded)?.value.orEmpty().isNotEmpty()
        SectionTitle(stringResource(R.string.home_favorites_title), action = if (chosen) stringResource(UiR.string.common_edit) else null, onAction = onEdit)
        LoadStateContent(state, onRetry, loading = { TLSkeleton(TLSkeletonShape.Card, rows = 1) }) { devices ->
            if (devices.isEmpty()) {
                TipCard(stringResource(R.string.home_favorites_empty), icon = TLIcons.Star) { TLButton(stringResource(R.string.home_favorites_choose), onEdit) }
            } else {
                TileGrid(devices) { device, modifier ->
                    DeviceTile(device.displayName, device.connectStatus, { onOpen(device.deviceIdentification) }, modifier, device.isGateway)
                }
            }
        }
    }

@Preview
@Composable
private fun FavoriteSectionPreview() = TLTheme {
    Column {
        FavoriteSection(LoadState.Loaded(listOf(SpaceDevice("d1", "一号温室温湿度"), SpaceDevice("d2", "水泵"))), {}, {}, {})
        FavoriteSection(LoadState.Loaded(emptyList()), {}, {}, {})
    }
}
