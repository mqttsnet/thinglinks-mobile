package com.mqttsnet.thinglinks.feature.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLIconButton
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.home.HomeRoutes
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.Guarded

/** 首页右上角的“添加” */
@Composable
internal fun AddMenu(routes: HomeRoutes) {
    var expanded by remember { mutableStateOf(false) }
    val run = { action: () -> Unit ->
        expanded = false
        action()
    }
    Box {
        TLIconButton(TLIcons.Plus, stringResource(R.string.home_add), { expanded = true })
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            MenuRow(stringResource(R.string.scan_title), TLIcons.Scan) { run(routes.scan) }
            Guarded(AppResource.SPACE_ADD) { MenuRow(stringResource(R.string.space_create_title), TLIcons.Layers) { run(routes.createSpace) } }
            MenuRow(stringResource(R.string.space_join_title), TLIcons.UserPlus) { run(routes.joinSpace) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddMenuPreview() = TLTheme { AddMenu(HomeRoutes({ _, _ -> }, {}, {}, {}, {}, {}, {}, {})) }
