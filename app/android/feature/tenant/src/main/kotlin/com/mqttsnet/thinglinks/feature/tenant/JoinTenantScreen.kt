package com.mqttsnet.thinglinks.feature.tenant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLDialog
import com.mqttsnet.thinglinks.designsystem.component.TLDialogAction
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.tenant.components.TenantMark
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ReloadEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.rememberToast

@Composable
fun JoinTenantScreen(model: JoinTenantViewModel, onBack: () -> Unit) {
    val keyword by model.keyword.collectAsStateWithLifecycle()
    val state by model.tenants.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<JoinableTenant?>(null) }
    ReloadEffect(load = model.tenants::load)
    ScreenScaffold(stringResource(R.string.tenant_join_title), onBack = onBack, toast = rememberToast(model.submission), busy = pending != null) {
        TLTextField(stringResource(R.string.tenant_join_search), keyword, model::search)
        LoadStateContent(state, model.tenants::load) { tenants ->
            if (tenants.isEmpty()) TLStateView(TLStateKind.Empty, title = stringResource(R.string.tenant_join_empty))
            tenants.forEach { JoinableCard(it, onClick = { selected = it }) }
        }
    }
    selected?.let { tenant ->
        val join = TLDialogAction(stringResource(UiR.string.tenant_join_action)) {
            selected = null
            model.join(tenant.id)
        }
        TLDialog(stringResource(R.string.tenant_join_confirm, tenant.name), listOf(join), onCancel = { selected = null })
    }
}

@Composable
private fun JoinableCard(tenant: JoinableTenant, onClick: () -> Unit) =
    TLCard { TLListRow(tenant.name, detail = tenant.describe?.ifBlank { null }, onClick = onClick, leading = { TenantMark(tenant.name) }) }

@Preview
@Composable
private fun JoinableCardPreview() = TLTheme { JoinableCard(JoinableTenant("8", "示例园区", describe = "智慧农业示范园区"), onClick = {}) }
