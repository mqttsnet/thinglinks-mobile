package com.mqttsnet.thinglinks.feature.tenant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.tenant.components.TenantMark
import com.mqttsnet.thinglinks.ui.ConfirmDialog
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.rememberNotice

@Composable
fun JoinTenantScreen(model: JoinTenantViewModel, onBack: () -> Unit) {
    val keyword by model.keyword.collectAsStateWithLifecycle()
    val state by model.tenants.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<JoinableTenant?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { model.tenants.load() }
    ScreenScaffold(stringResource(R.string.tenant_join_title), onBack = onBack, notice = rememberNotice(model.submission), busy = pending != null) {
        TLTextField(stringResource(R.string.tenant_join_search), keyword, model::search)
        LoadStateContent(state, model.tenants::load) { tenants ->
            if (tenants.isEmpty()) TLStateView(TLStateKind.Empty, title = stringResource(R.string.tenant_join_empty))
            tenants.forEach { JoinableCard(it, onClick = { selected = it }) }
        }
    }
    selected?.let { tenant ->
        ConfirmDialog(
            stringResource(R.string.tenant_join_confirm, tenant.name),
            stringResource(UiR.string.tenant_join_action),
            onConfirm = { model.join(tenant.id) },
            onDismiss = { selected = null },
        )
    }
}

@Composable
private fun JoinableCard(tenant: JoinableTenant, onClick: () -> Unit) =
    TLCard { TLListRow(tenant.name, detail = tenant.describe?.ifBlank { null }, onClick = onClick, leading = { TenantMark(tenant.name) }) }

@Preview
@Composable
private fun JoinableCardPreview() = TLTheme { JoinableCard(JoinableTenant("8", "示例园区", describe = "智慧农业示范园区"), onClick = {}) }
