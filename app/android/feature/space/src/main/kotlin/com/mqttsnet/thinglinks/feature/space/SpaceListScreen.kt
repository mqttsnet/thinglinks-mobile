package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.components.SpaceCard
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.ui.ListScaffold
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.loadState

@Composable
fun SpaceListScreen(model: SpaceListViewModel, onOpen: (id: String) -> Unit, onScan: () -> Unit, onCreate: () -> Unit, onBack: () -> Unit) {
    val state by model.spaces.state.collectAsStateWithLifecycle()
    val access by model.access.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { model.spaces.load() }
    ListScaffold(
        stringResource(R.string.space_list_title),
        onBack = onBack,
        actions = { IconButton(onScan) { Icon(painterResource(TLIcons.Scan), contentDescription = stringResource(UiR.string.scan_title)) } },
    ) {
        loadState(state, model.spaces::load) { spaceItems(it, onOpen) }
        if (access.access.has(AppResource.SPACE_ADD)) {
            item { TLButton(stringResource(UiR.string.space_create_title), onCreate, Modifier.fillMaxWidth()) }
        }
    }
}

private fun LazyListScope.spaceItems(list: SpaceList, onOpen: (id: String) -> Unit) {
    if (list.spaces.isEmpty()) item { TLStateView(TLStateKind.Empty, title = stringResource(R.string.space_list_empty)) }
    items(list.spaces, key = { it.id }) { SpaceCard(it, onHome = it.id == list.homeId, onClick = { onOpen(it.id) }) }
}

@Preview
@Composable
private fun SpaceListPreview() = TLTheme {
    ListScaffold("空间", onBack = {}) { spaceItems(SpaceList(listOf(SpaceSummary("1", "示范园", memberType = 2), SpaceSummary("2", "二号温室", memberType = 0)), homeId = "1"), {}) }
}
