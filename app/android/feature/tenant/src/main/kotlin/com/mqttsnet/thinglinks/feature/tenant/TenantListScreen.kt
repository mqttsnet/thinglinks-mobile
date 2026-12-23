package com.mqttsnet.thinglinks.feature.tenant

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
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
            if (tenants.isEmpty()) {
                TLStateView(TLStateKind.Empty, title = stringResource(R.string.tenant_none_title))
            } else {
                TLCard(Modifier.selectableGroup()) {
                    tenants.forEach { TenantRow(it, it.id == model.currentId, onEnter = { model.enter(it.id) }, onSetDefault = { model.setDefault(it.id) }) }
                }
            }
        }
        TLButton(stringResource(R.string.tenant_list_join_other), onJoin, Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
    }
}

@Composable
private fun TenantRow(tenant: Tenant, current: Boolean, onEnter: () -> Unit, onSetDefault: () -> Unit) {
    val colors = TLTheme.colors
    val default = tenant.isDefault == true
    val marks = listOfNotNull(
        if (current) stringResource(R.string.tenant_list_current) else null,
        if (default) stringResource(R.string.tenant_list_default) else null,
        if (tenant.available) null else stringResource(R.string.tenant_list_disabled),
    )
    TLListRow(
        tenant.name,
        Modifier.selectable(current, enabled = tenant.available, role = Role.RadioButton, onClick = onEnter),
        detail = marks.joinToString(" · ").ifEmpty { null },
        leading = { Icon(painterResource(TLIcons.Check), contentDescription = null, Modifier.alpha(if (current) 1f else 0f), tint = colors.brand) },
        trailing = {
            if (tenant.available && !default) {
                TextButton(onSetDefault, colors = ButtonDefaults.textButtonColors(contentColor = colors.brand)) { Text(stringResource(R.string.tenant_list_set_default)) }
            }
        },
    )
}
