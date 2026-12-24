package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLAvatar
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.SpaceMember
import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.GuardedButton

/** @param role 我在这个空间里的身份 */
@Composable
internal fun MembersCard(members: List<SpaceMember>, role: SpaceRole, onOpen: () -> Unit, onInvite: () -> Unit) = TLCard {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).clickable(role = Role.Button, onClick = onOpen).heightIn(min = 72.dp).padding(TLSize.space4),
            Arrangement.spacedBy(TLSize.space2),
            Alignment.CenterVertically,
        ) {
            // 字号大时人数换到头像下面
            FlowRow(Modifier.weight(1f), Arrangement.spacedBy(TLSize.space2), itemVerticalAlignment = Alignment.CenterVertically) {
                // 头像叠在一起，后一个压住前一个的边
                Row(horizontalArrangement = Arrangement.spacedBy((-12).dp)) {
                    members.take(4).forEach { TLAvatar(it.nickName.orEmpty(), Modifier.background(TLTheme.colors.surfaceCard, CircleShape).padding(2.dp)) }
                }
                Text(stringResource(R.string.space_detail_member_count, members.size), color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(painterResource(TLIcons.ChevronRight), contentDescription = null, Modifier.size(16.dp), tint = TLTheme.colors.textTertiary)
        }
        val end = Modifier.padding(end = TLSize.space4)
        GuardedButton(stringResource(R.string.space_invite_action), SpaceAction.MANAGE_MEMBERS, role, onInvite, end, TLButtonVariant.Secondary)
    }
}

@Preview
@Composable
private fun MembersCardPreview() = TLTheme {
    MembersCard(listOf("小禾", "阿泽", "星野", "榴莲", "小满").mapIndexed { index, name -> SpaceMember("$index", name) }, SpaceRole.ADMIN, {}, {})
}
