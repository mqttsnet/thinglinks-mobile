package com.mqttsnet.thinglinks.feature.alarm

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.ScreenScaffold

@Composable
fun AlarmListScreen(title: String) = ScreenScaffold(title) {
    TLStateView(TLStateKind.Empty, title = stringResource(R.string.alarm_list_empty))
}
