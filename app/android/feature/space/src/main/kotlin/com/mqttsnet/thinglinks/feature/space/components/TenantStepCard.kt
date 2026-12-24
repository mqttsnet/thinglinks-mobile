package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.R as DesignR
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.tenant.TenantEntry
import com.mqttsnet.thinglinks.feature.tenant.TenantStep
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.TipCard

/** 邀请属于其他企业：确认后切换或加入。停用时只说明原因 */
@Composable
internal fun TenantStepCard(entry: TenantEntry, busy: Boolean, onEnter: () -> Unit, onCancel: () -> Unit) {
    val name = entry.name ?: stringResource(R.string.space_join_other_tenant)
    val join = entry.step == TenantStep.JOIN
    if (entry.step == TenantStep.DISABLED) return TipCard(stringResource(R.string.space_join_disabled, name), icon = TLIcons.Lock, warn = true)
    TipCard(stringResource(if (join) R.string.space_join_join_tenant else R.string.space_join_switch, name), icon = TLIcons.Building) {
        TLButton(stringResource(if (join) UiR.string.tenant_join_action else UiR.string.tenant_switch), onEnter, Modifier.fillMaxWidth(), loading = busy)
        TLButton(stringResource(DesignR.string.common_cancel), onCancel, Modifier.fillMaxWidth(), TLButtonVariant.Secondary, enabled = !busy)
    }
}

@Preview
@Composable
private fun TenantStepCardPreview() = TLTheme {
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        TenantStepCard(TenantEntry("8", TenantStep.SWITCH, "示例园区"), busy = false, {}, {})
        TenantStepCard(TenantEntry("8", TenantStep.JOIN, null), busy = true, {}, {})
        TenantStepCard(TenantEntry("8", TenantStep.DISABLED, "示例园区"), busy = false, {}, {})
    }
}
