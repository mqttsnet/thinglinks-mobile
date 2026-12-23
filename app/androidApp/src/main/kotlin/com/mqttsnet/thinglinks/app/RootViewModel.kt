package com.mqttsnet.thinglinks.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import kotlinx.coroutines.launch

/** 跟随 Activity，切换企业和旋转屏幕时都不重建，权限只有一处在更新 */
class RootViewModel(client: ThingLinks) : ViewModel() {
    init {
        viewModelScope.launch { client.access.keepUpdated() }
    }
}
