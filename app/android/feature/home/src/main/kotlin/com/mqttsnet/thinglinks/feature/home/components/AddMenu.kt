package com.mqttsnet.thinglinks.feature.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.home.HomeRoutes
import com.mqttsnet.thinglinks.feature.home.R
import com.mqttsnet.thinglinks.ui.R as UiR

/** 首页右上角的“添加” */
@Composable
internal fun AddMenu(canCreate: Boolean, routes: HomeRoutes) {
    var expanded by remember { mutableStateOf(false) }
    val run = { action: () -> Unit ->
        expanded = false
        action()
    }
    Box {
        IconButton({ expanded = true }) { Icon(painterResource(TLIcons.Plus), contentDescription = stringResource(R.string.home_add)) }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            MenuRow(stringResource(UiR.string.scan_title), TLIcons.Scan) { run(routes.scan) }
            if (canCreate) MenuRow(stringResource(UiR.string.space_create_title), TLIcons.Layers) { run(routes.createSpace) }
            MenuRow(stringResource(UiR.string.space_join_title), TLIcons.UserPlus) { run(routes.joinSpace) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddMenuPreview() = TLTheme { AddMenu(canCreate = true, HomeRoutes({ _, _ -> }, {}, {}, {}, {}, {}, {}, {})) }
