package com.mqttsnet.thinglinks.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.version.VersionChecker
import com.mqttsnet.thinglinks.ui.UnsavedChanges
import kotlinx.coroutines.launch

/** 跟随 Activity，切换企业和旋转屏幕时都不重建，权限和要打开的目标都只有一处在处理 */
class RootViewModel(client: ThingLinks, links: LinkInbox, versions: VersionChecker) : ViewModel() {
    val unsaved = UnsavedChanges()
    val opener = TargetOpener(client, viewModelScope, unsaved)
    val reminder = UpdateReminder(versions, viewModelScope)

    init {
        viewModelScope.launch { client.access.keepUpdated() }
        viewModelScope.launch { links.deliver(client.pending) }
    }
}
