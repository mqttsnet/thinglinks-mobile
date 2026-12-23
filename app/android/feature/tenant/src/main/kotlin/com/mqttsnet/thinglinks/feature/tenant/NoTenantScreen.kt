package com.mqttsnet.thinglinks.feature.tenant

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SignOutButton
import com.mqttsnet.thinglinks.ui.rememberNotice

@Composable
fun NoTenantScreen(model: NoTenantViewModel, onJoin: () -> Unit) {
    val waiting by model.waiting.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    ScreenScaffold(title = null, notice = rememberNotice(model.submission)) {
        TLStateView(
            TLStateKind.Empty,
            // 刷新后说明变了要读出来
            Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            title = stringResource(R.string.tenant_none_title),
            message = stringResource(if (waiting) R.string.tenant_none_pending else R.string.tenant_none_message),
        )
        TLButton(stringResource(R.string.tenant_join_title), onJoin, Modifier.fillMaxWidth())
        TLButton(
            stringResource(UiR.string.common_refresh),
            model::refresh,
            Modifier.fillMaxWidth(),
            TLButtonVariant.Secondary,
            enabled = pending == null,
            loading = pending == NoTenantViewModel.REFRESH,
        )
        SignOutButton(model::signOut, enabled = pending == null, loading = pending == NoTenantViewModel.SIGN_OUT)
    }
}
