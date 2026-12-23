package com.mqttsnet.thinglinks.feature.tenant.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLCardTone
import com.mqttsnet.thinglinks.designsystem.component.TLTag
import com.mqttsnet.thinglinks.designsystem.component.TLTagTone
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.tenant.R
import com.mqttsnet.thinglinks.feature.tenant.Tenant
import com.mqttsnet.thinglinks.ui.R as UiR

/** 我的一家企业。当前企业是重点卡；其他企业点一下切换过去，停用的不能点 */
@Composable
internal fun TenantCard(tenant: Tenant, current: Boolean, onEnter: () -> Unit, onSetDefault: () -> Unit) {
    val default = tenant.isDefault == true
    TLCard(tone = if (current) TLCardTone.Hero else TLCardTone.Plain) {
        val enter = Modifier.clickable(enabled = tenant.available, onClickLabel = stringResource(UiR.string.tenant_switch), role = Role.Button, onClick = onEnter)
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (current) Modifier else enter)
                .heightIn(min = 76.dp)
                .padding(TLSize.space4),
            Arrangement.spacedBy(TLSize.space3),
            Alignment.CenterVertically,
        ) {
            // 状态标签不跟着变淡，否则看不清为什么不能点
            Row(Modifier.alpha(if (tenant.available) 1f else 0.5f)) { TenantMark(tenant.name) }
            Column(Modifier.weight(1f), Arrangement.spacedBy(TLSize.space1)) {
                Text(tenant.name, color = TLTheme.colors.run { if (tenant.available) textPrimary else textSecondary }, style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(TLSize.space1), verticalArrangement = Arrangement.spacedBy(TLSize.space1)) {
                    if (current) TLTag(stringResource(R.string.tenant_list_current))
                    if (default) TLTag(stringResource(R.string.tenant_list_default), tone = TLTagTone.Brand)
                    if (!tenant.available) TLTag(stringResource(R.string.tenant_list_disabled), tone = TLTagTone.Warn)
                }
            }
            if (tenant.available && !default) {
                TextButton(onSetDefault, colors = ButtonDefaults.textButtonColors(contentColor = TLTheme.colors.brand)) { Text(stringResource(R.string.tenant_list_set_default)) }
            }
        }
    }
}

@Preview
@Composable
private fun TenantCardPreview() = TLTheme {
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        TenantCard(Tenant("1", "示例企业", isDefault = true), current = true, {}, {})
        TenantCard(Tenant("2", "示例园区"), current = false, {}, {})
        TenantCard(Tenant("3", "停用的企业", state = false), current = false, {}, {})
    }
}
