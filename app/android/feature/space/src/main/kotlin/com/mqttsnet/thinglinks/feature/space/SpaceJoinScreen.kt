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
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.rememberNotice

@Composable
fun SpaceJoinScreen(model: SpaceJoinViewModel, onJoined: (id: String) -> Unit, onBack: () -> Unit) {
    val token by model.token.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val joined by model.joined.collectAsStateWithLifecycle()
    LaunchedEffect(joined) { joined?.let(onJoined) }
    ScreenScaffold(stringResource(UiR.string.space_join_title), onBack = onBack, notice = rememberNotice(model.submission)) {
        TLTextField(stringResource(R.string.space_invite_code), token, model::setToken, placeholder = stringResource(R.string.space_join_placeholder))
        TLButton(
            stringResource(R.string.space_join_action),
            model::join,
            Modifier.fillMaxWidth(),
            enabled = token.isNotBlank(),
            loading = pending != null,
        )
    }
}
