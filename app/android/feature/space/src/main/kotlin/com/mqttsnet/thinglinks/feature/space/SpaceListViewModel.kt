package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.HomeSpaceStore
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.homeSpaceOf

/** @param homeId 首页正在显示的空间 */
data class SpaceList(val spaces: List<SpaceSummary>, val homeId: String?)

class SpaceListViewModel(client: ThingLinks, store: HomeSpaceStore) : ViewModel() {
    val access = client.access.state
    val spaces = Loader(viewModelScope) { client.spaces.mine().let { SpaceList(it, homeSpaceOf(it, store.load())?.id) } }
}
