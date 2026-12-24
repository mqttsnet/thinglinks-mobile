package com.mqttsnet.thinglinks.feature.device

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.ScreenScaffold

@Composable
fun DeviceListScreen(title: String) = ScreenScaffold(title) {
    TLStateView(TLStateKind.Empty, title = stringResource(R.string.device_list_empty))
}
