package com.mqttsnet.thinglinks.feature.me

import androidx.compose.runtime.Composable
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.ui.ScreenScaffold

@Composable
fun MeScreen(title: String) = ScreenScaffold(title) {
    TLStateView(TLStateKind.SignedOut)
}
