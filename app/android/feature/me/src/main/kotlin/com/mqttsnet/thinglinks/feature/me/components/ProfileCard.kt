package com.mqttsnet.thinglinks.feature.me.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLAvatar
import com.mqttsnet.thinglinks.designsystem.component.TLAvatarSize
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLCardTone
import com.mqttsnet.thinglinks.designsystem.component.TLTag
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.me.Me
import com.mqttsnet.thinglinks.feature.me.R
import com.mqttsnet.thinglinks.feature.user.User
import com.mqttsnet.thinglinks.ui.R as UiR

/** 我的资料和当前企业，点企业进我的企业 */
@Composable
internal fun ProfileCard(me: Me, onOpenTenants: () -> Unit) = TLCard(tone = TLCardTone.Hero) {
    val mobile = me.user.mobile?.masked()
    val name = me.user.nickName?.ifBlank { null } ?: mobile.orEmpty()
    Column(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space4)) {
        Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space3), verticalAlignment = Alignment.CenterVertically) {
            TLAvatar(name, size = TLAvatarSize.L)
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleLarge)
                if (mobile != null && mobile != name) Text(mobile, style = MaterialTheme.typography.bodySmall)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(TLSize.radiusM))
                .background(TLTheme.colors.brandSoft)
                .clickable(role = Role.Button, onClick = onOpenTenants)
                .heightIn(min = 56.dp)
                .padding(horizontal = TLSize.space4, vertical = TLSize.space2),
            Arrangement.spacedBy(TLSize.space3),
            Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.me_tenant), style = MaterialTheme.typography.bodySmall)
                me.tenantName?.let { Text(it, style = MaterialTheme.typography.labelLarge) }
            }
            TLTag(stringResource(UiR.string.tenant_switch))
        }
    }
}

/** 只留前 3 位和后 4 位 */
private fun String.masked() = replace(Regex("^(\\d{3})\\d+(\\d{4})$"), "$1****$2")

@Preview
@Composable
private fun ProfileCardPreview() = TLTheme { ProfileCard(Me(User("1", "小禾", "10000000000"), "示例企业"), {}) }

@Preview(fontScale = 1.8f)
@Composable
private fun ProfileCardDarkPreview() = TLTheme(dark = true) { ProfileCard(Me(User("1", mobile = "10000000000"), "名称很长的示例农业科技有限公司"), {}) }
