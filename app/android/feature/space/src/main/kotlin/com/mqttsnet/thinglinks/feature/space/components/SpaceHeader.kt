package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLCardTone
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.SpaceDetail
import com.mqttsnet.thinglinks.strings.R

/**
 * 空间详情的重点卡：名称、我的角色、三个数字，以及首页是不是在显示它
 *
 * @param onShowOnHome 没有首页时传 null，这一项不显示
 */
@Composable
internal fun SpaceHeader(space: SpaceDetail, onHome: Boolean, onShowOnHome: (() -> Unit)?) = TLCard(tone = TLCardTone.Hero) {
    Column(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space4)) {
        Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space3), verticalAlignment = Alignment.CenterVertically) {
            SpaceThumb()
            Column(Modifier.weight(1f)) {
                Text(space.spaceName, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.space_detail_role, stringResource(space.role.label)), style = MaterialTheme.typography.bodySmall)
                space.fullName?.ifBlank { null }?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(TLSize.space2)) {
            val online = space.devices.count { it.connectStatus == ConnectStatus.ONLINE }
            Count("$online/${space.devices.size}", stringResource(R.string.space_detail_online), Modifier.weight(1f))
            Count("${space.rooms.size}", stringResource(R.string.space_detail_rooms), Modifier.weight(1f))
            Count("${space.members.size}", stringResource(R.string.space_detail_members), Modifier.weight(1f))
        }
        if (onShowOnHome == null) return@Column
        if (onHome) {
            Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space1), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(TLIcons.Home), contentDescription = null, Modifier.size(18.dp))
                Text(stringResource(R.string.space_list_on_home), style = MaterialTheme.typography.bodySmall)
            }
        } else {
            TLButton(stringResource(R.string.space_detail_show_on_home), onShowOnHome)
        }
    }
}

@Composable
private fun Count(value: String, label: String, modifier: Modifier) = Column(modifier.semantics(mergeDescendants = true) {}) {
    Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
    Text(label, style = MaterialTheme.typography.bodySmall)
}

@Preview
@Composable
private fun SpaceHeaderPreview() = TLTheme { SpaceHeader(SpaceDetail("1", "示范园", "一号路 8 号", memberType = 2), onHome = false, {}) }

@Preview(fontScale = 1.8f)
@Composable
private fun SpaceHeaderDarkPreview() = TLTheme(dark = true) { SpaceHeader(SpaceDetail("1", "示范园", memberType = 0), onHome = true, {}) }
