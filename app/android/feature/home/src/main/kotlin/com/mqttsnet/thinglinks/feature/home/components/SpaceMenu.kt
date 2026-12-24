package com.mqttsnet.thinglinks.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.home.HomeRoutes
import com.mqttsnet.thinglinks.feature.home.HomeSpaces
import com.mqttsnet.thinglinks.feature.space.SpaceSummary
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.Guarded

/**
 * 首页标题：空间名称，点开可以换空间、管理空间、切换企业
 *
 * @param title 还没有空间时显示的标题
 */
@Composable
internal fun SpaceMenu(title: String, spaces: HomeSpaces?, onSelect: (SpaceSummary) -> Unit, routes: HomeRoutes) {
    var expanded by remember { mutableStateOf(false) }
    val run = { action: () -> Unit ->
        expanded = false
        action()
    }
    Box {
        Row(
            Modifier.clickable(onClickLabel = stringResource(R.string.home_switch_space), role = Role.DropdownList) { expanded = true }.heightIn(min = 48.dp),
            Arrangement.spacedBy(TLSize.space1),
            Alignment.CenterVertically,
        ) {
            Text(spaces?.current?.spaceName ?: title, Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(painterResource(TLIcons.ChevronDown), contentDescription = null, Modifier.size(20.dp))
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            spaces?.all?.forEach { space ->
                val current = space.id == spaces.current?.id
                DropdownMenuItem(
                    text = { Text(space.spaceName) },
                    onClick = { run { onSelect(space) } },
                    modifier = Modifier.semantics { selected = current },
                    trailingIcon = { if (current) Icon(painterResource(TLIcons.Check), contentDescription = null, tint = TLTheme.colors.brand) },
                )
            }
            if (!spaces?.all.isNullOrEmpty()) HorizontalDivider()
            Guarded(AppResource.SPACE) { MenuRow(stringResource(R.string.home_manage_spaces), TLIcons.Layers) { run(routes.manageSpaces) } }
            MenuRow(stringResource(R.string.home_switch_tenant), TLIcons.Building) { run(routes.switchTenant) }
        }
    }
}

@Composable
internal fun MenuRow(text: String, icon: Int, onClick: () -> Unit) =
    DropdownMenuItem(text = { Text(text) }, onClick = onClick, leadingIcon = { Icon(painterResource(icon), contentDescription = null) })

@Preview(showBackground = true)
@Composable
private fun SpaceMenuPreview() = TLTheme {
    val space = SpaceSummary("11", "示范园")
    SpaceMenu("首页", HomeSpaces(listOf(space), space), {}, HomeRoutes({ _, _ -> }, {}, {}, {}, {}, {}, {}, {}))
}
