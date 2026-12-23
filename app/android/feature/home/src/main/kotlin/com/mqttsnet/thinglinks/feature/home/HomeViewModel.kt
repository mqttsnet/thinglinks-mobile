package com.mqttsnet.thinglinks.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader

class HomeViewModel(client: ThingLinks) : ViewModel() {
    val access = client.access.state
    val spaces = Loader(viewModelScope) { client.spaces.mine() }
}
