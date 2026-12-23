package com.mqttsnet.thinglinks.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.ScreenScaffold

@Composable
fun HomeScreen(title: String, model: HomeViewModel) {
    val session by model.session.collectAsStateWithLifecycle()
    val state by model.spaces.collectAsStateWithLifecycle()
    ScreenScaffold(title) {
        when {
            session == null -> TLStateView(TLStateKind.SignedOut, message = stringResource(R.string.home_signed_out_message))
            session?.tenantId == null -> TLStateView(
                TLStateKind.Empty,
                title = stringResource(R.string.home_no_tenant_title),
                message = stringResource(R.string.home_no_tenant_message),
            )
            else -> LoadStateContent(state, model::retry) { spaces ->
                if (spaces.isEmpty()) {
                    TLStateView(TLStateKind.Empty, title = stringResource(R.string.home_space_empty))
                } else {
                    TLCard {
                        spaces.forEach { TLListRow(it.spaceName, detail = stringResource(R.string.home_space_detail, it.deviceCount, it.memberCount)) }
                    }
                }
            }
        }
    }
}
