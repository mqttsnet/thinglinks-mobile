package com.mqttsnet.thinglinks.feature.home

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.access

@Composable
fun HomeScreen(title: String, model: HomeViewModel, onOpenSpace: (id: String) -> Unit, onCreateSpace: () -> Unit, onJoinSpace: () -> Unit) {
    val state by model.spaces.state.collectAsStateWithLifecycle()
    val access by model.access.collectAsStateWithLifecycle()
    // 创建、加入、退出空间后回到这里，也靠它刷新
    LifecycleEventEffect(Lifecycle.Event.ON_START) { model.spaces.load() }
    ScreenScaffold(title) {
        LoadStateContent(state, model.spaces::load) { spaces ->
            if (spaces.isEmpty()) {
                TLStateView(TLStateKind.Empty, title = stringResource(R.string.home_space_empty))
            } else {
                TLCard {
                    spaces.forEach {
                        TLListRow(it.spaceName, detail = stringResource(R.string.home_space_detail, it.deviceCount, it.memberCount), onClick = { onOpenSpace(it.id) })
                    }
                }
            }
        }
        TLCard {
            if (access.access.has(AppResource.SPACE_ADD)) EntryRow(stringResource(UiR.string.space_create_title), TLIcons.Plus, onCreateSpace)
            EntryRow(stringResource(UiR.string.space_join_title), TLIcons.UserPlus, onJoinSpace)
        }
    }
}

@Composable
private fun EntryRow(title: String, icon: Int, onClick: () -> Unit) =
    TLListRow(title, onClick = onClick, leading = { Icon(painterResource(icon), contentDescription = null, tint = TLTheme.colors.brand) })
