package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.FormCard
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.RecoverEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SectionTitle
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.TrackUnsaved
import com.mqttsnet.thinglinks.ui.recover
import com.mqttsnet.thinglinks.ui.rememberNotice

/** @param onClosed 空间已经不存在，离开和它有关的页面 */
@Composable
fun SpaceDeviceFormScreen(model: SpaceDeviceFormViewModel, onSaved: () -> Unit, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.rooms.state.collectAsStateWithLifecycle()
    val form by model.form.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val saved by model.saved.collectAsStateWithLifecycle()
    LaunchedEffect(saved) { if (saved) onSaved() }
    RecoverEffect(model.rooms::recover)
    TrackUnsaved(model.changed(form))
    ScreenScaffold(stringResource(R.string.space_device_edit), onBack = onBack, notice = rememberNotice(model.submission)) {
        LoadStateContent(state, model.rooms::load) { rooms ->
            val current = form ?: return@LoadStateContent TLStateView(TLStateKind.Empty, title = stringResource(R.string.space_device_gone))
            FormCard {
                TLTextField(
                    stringResource(R.string.space_device_alias),
                    current.alias,
                    { model.change(current.copy(alias = it)) },
                    placeholder = stringResource(R.string.space_device_alias_hint),
                    maxLength = 50,
                )
            }
            SectionTitle(stringResource(R.string.space_device_room))
            RoomChoice(rooms, current.roomId) { model.change(current.copy(roomId = it)) }
            TLButton(stringResource(UiR.string.common_save), model::save, Modifier.fillMaxWidth(), loading = pending != null)
        }
    }
    SpaceGoneDialog(state, onClosed)
}

/** @param selected 为 null 表示不分配 */
@Composable
private fun RoomChoice(rooms: List<SpaceRoom>, selected: String?, onSelect: (id: String?) -> Unit) = TLCard(Modifier.selectableGroup()) {
    val none = null to stringResource(R.string.space_device_room_none)
    (listOf(none) + rooms.map { it.id to it.roomName }).forEach { (id, name) ->
        TLListRow(name, Modifier.selectable(id == selected, role = Role.RadioButton) { onSelect(id) }, trailing = { RadioButton(id == selected, onClick = null) })
    }
}

@Preview
@Composable
private fun RoomChoicePreview() = TLTheme { RoomChoice(listOf(SpaceRoom("r1", "一号温室"), SpaceRoom("r2", "泵房")), "r1") {} }
