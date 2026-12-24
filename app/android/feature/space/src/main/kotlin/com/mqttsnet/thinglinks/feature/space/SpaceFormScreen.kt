package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.ui.FormCard
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.RecoverEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.TrackUnsaved
import com.mqttsnet.thinglinks.ui.recover
import com.mqttsnet.thinglinks.ui.rememberNotice

/** @param onClosed 空间已经不存在，离开和它有关的页面 */
@Composable
fun SpaceFormScreen(model: SpaceFormViewModel, onSaved: (id: String) -> Unit, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.original.state.collectAsStateWithLifecycle()
    val form by model.form.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val saved by model.saved.collectAsStateWithLifecycle()
    LaunchedEffect(saved) { saved?.let(onSaved) }
    RecoverEffect(model.original::recover)
    TrackUnsaved(model.changed(form))
    ScreenScaffold(
        stringResource(if (model.creating) UiR.string.space_create_title else R.string.space_edit_title),
        onBack = onBack,
        notice = rememberNotice(model.submission),
    ) {
        LoadStateContent(state, model.original::load) {
            val current = form ?: return@LoadStateContent
            FormCard {
                TLTextField(
                    stringResource(R.string.space_form_name),
                    current.name,
                    { model.change(current.copy(name = it)) },
                    error = if (current.nameMissing) stringResource(R.string.space_form_name_required) else null,
                    maxLength = 50,
                )
                TLTextField(stringResource(R.string.space_form_address), current.address, { model.change(current.copy(address = it)) }, maxLength = 500)
                TLTextField(
                    stringResource(R.string.space_form_remark),
                    current.remark,
                    { model.change(current.copy(remark = it)) },
                    maxLength = 500,
                    multiline = true,
                )
            }
            TLButton(stringResource(UiR.string.common_save), model::save, Modifier.fillMaxWidth(), loading = pending != null)
        }
    }
    SpaceGoneDialog(state, onClosed)
}
