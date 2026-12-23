package com.mqttsnet.thinglinks.feature.tenant

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.feature.tenant.components.TenantCard
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.rememberNotice

@Composable
fun TenantListScreen(model: TenantListViewModel, onJoin: () -> Unit, onBack: () -> Unit) {
    val state by model.tenants.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { model.tenants.load() }
    ScreenScaffold(stringResource(R.string.tenant_list_title), onBack = onBack, notice = rememberNotice(model.submission), busy = pending != null) {
        LoadStateContent(state, model.tenants::load) { tenants ->
            if (tenants.isEmpty()) TLStateView(TLStateKind.Empty, title = stringResource(R.string.tenant_none_title))
            // 当前企业是重点卡，放在最前面
            tenants.sortedByDescending { it.id == model.currentId }.forEach {
                TenantCard(it, it.id == model.currentId, onEnter = { model.enter(it.id) }, onSetDefault = { model.setDefault(it.id) })
            }
        }
        TLButton(stringResource(R.string.tenant_list_join_other), onJoin, Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
    }
}
