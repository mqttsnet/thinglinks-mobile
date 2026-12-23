package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.SpaceSummary

/** 空间列表里的一个空间。首页正在显示的带房子图标 */
@Composable
internal fun SpaceCard(space: SpaceSummary, onHome: Boolean, onClick: () -> Unit) = TLCard {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(TLSize.space4),
        Arrangement.spacedBy(TLSize.space3),
        Alignment.CenterVertically,
    ) {
        SpaceThumb()
        Column(Modifier.weight(1f), Arrangement.spacedBy(TLSize.space1)) {
            Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space1), verticalAlignment = Alignment.CenterVertically) {
                Text(space.spaceName, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleMedium)
                if (onHome) {
                    Icon(painterResource(TLIcons.Home), stringResource(R.string.space_list_on_home), Modifier.size(18.dp), tint = TLTheme.colors.brand)
                }
            }
            Text(
                stringResource(R.string.space_list_detail, space.deviceCount, space.memberCount),
                color = TLTheme.colors.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
            RoleTag(space.role)
        }
    }
}

@Preview
@Composable
private fun SpaceCardPreview() = TLTheme {
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        SpaceCard(SpaceSummary("1", "示范园", memberCount = 4, deviceCount = 12, memberType = 2), onHome = true, {})
        SpaceCard(SpaceSummary("2", "名称很长的二号温室和育苗大棚", memberCount = 1, memberType = 0), onHome = false, {})
    }
}
