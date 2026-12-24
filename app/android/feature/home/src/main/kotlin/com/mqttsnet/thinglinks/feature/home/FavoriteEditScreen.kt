package com.mqttsnet.thinglinks.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.SpaceDevice
import com.mqttsnet.thinglinks.feature.space.SpaceRepository
import com.mqttsnet.thinglinks.ui.ListScaffold
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.RecoverEffect
import com.mqttsnet.thinglinks.ui.ReorderButtons
import com.mqttsnet.thinglinks.ui.SectionTitle
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.TrackUnsaved
import com.mqttsnet.thinglinks.ui.loadState
import com.mqttsnet.thinglinks.ui.recover
import com.mqttsnet.thinglinks.ui.rememberNotice

/** @param onClosed 空间已经不存在，离开和它有关的页面 */
@Composable
fun FavoriteEditScreen(model: FavoriteEditViewModel, onSaved: () -> Unit, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.original.state.collectAsStateWithLifecycle()
    val draft by model.draft.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val saved by model.saved.collectAsStateWithLifecycle()
    val notice = rememberNotice(model.submission)
    val limit = stringResource(UiR.string.favorite_edit_limit, SpaceRepository.MAX_FAVORITES)
    LaunchedEffect(saved) { if (saved) onSaved() }
    RecoverEffect(model.original::recover)
    TrackUnsaved(model.changed(draft))
    ListScaffold(
        stringResource(R.string.favorite_edit_title),
        onBack = onBack,
        notice = notice,
        busy = pending != null,
        actions = {
            // 列表可能很长，放在标题栏里才随时够得着
            TextButton(model::save, enabled = draft != null && pending == null, colors = ButtonDefaults.textButtonColors(contentColor = TLTheme.colors.brand)) {
                Text(stringResource(UiR.string.common_save))
            }
        },
    ) {
        loadState(state, model.original::load) {
            val current = draft ?: return@loadState
            draftItems(current, limit, model::change, onFull = { notice.show(limit) })
        }
    }
    SpaceGoneDialog(state, onClosed)
}

private fun LazyListScope.draftItems(draft: FavoriteDraft, limit: String, change: (FavoriteDraft.() -> FavoriteDraft) -> Unit, onFull: () -> Unit) {
    item { SectionTitle(stringResource(R.string.favorite_edit_selected)) }
    if (draft.selected.isEmpty()) item { Hint(stringResource(R.string.home_favorites_empty)) }
    itemsIndexed(draft.selected, key = { _, device -> device.deviceIdentification }) { index, device ->
        DeviceRow(device, Modifier.animateItem()) {
            ReorderButtons(device.displayName, index, draft.selected.size, onMove = { to -> change { move(index, to) } })
            IconButton({ change { remove(device) } }) {
                Icon(painterResource(TLIcons.Close), contentDescription = stringResource(R.string.favorite_edit_remove, device.displayName))
            }
        }
    }
    if (draft.full) item { Hint(limit) }
    item { SectionTitle(stringResource(R.string.favorite_edit_others)) }
    if (draft.others.isEmpty()) item { Hint(stringResource(R.string.favorite_edit_others_empty)) }
    items(draft.others, key = { it.deviceIdentification }) { device ->
        val add = Modifier.clickable(role = Role.Button, onClickLabel = stringResource(R.string.favorite_edit_add)) { if (draft.full) onFull() else change { add(device) } }
        DeviceRow(device, Modifier.animateItem(), add) { Icon(painterResource(TLIcons.Plus), contentDescription = null, tint = TLTheme.colors.brand) }
    }
}

@Composable
private fun DeviceRow(device: SpaceDevice, modifier: Modifier, row: Modifier = Modifier, actions: @Composable () -> Unit) =
    TLCard(modifier) { TLListRow(device.displayName, row, detail = device.productName, trailing = actions) }

@Composable
private fun Hint(text: String) = Text(text, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium)

@Preview
@Composable
private fun FavoriteEditPreview() = TLTheme {
    ListScaffold("编辑常用设备") {
        draftItems(FavoriteDraft(listOf(SpaceDevice("d1", "一号温室温湿度"), SpaceDevice("d2", "水泵")), listOf(SpaceDevice("d3", "网关"))), "最多 20 个", {}, {})
    }
}
