package com.mqttsnet.thinglinks.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.NetworkMonitor
import com.mqttsnet.thinglinks.core.network.recovered
import com.mqttsnet.thinglinks.feature.version.VersionChecker
import com.mqttsnet.thinglinks.ui.UnsavedChanges
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

/** 跟随 Activity，切换企业和旋转屏幕时都不重建，权限和要打开的目标都只有一处在处理 */
class RootViewModel(client: ThingLinks, links: LinkInbox, versions: VersionChecker, network: NetworkMonitor) : ViewModel() {
    val unsaved = UnsavedChanges()
    val opener = TargetOpener(client, viewModelScope, unsaved)
    val reminder = UpdateReminder(versions, viewModelScope)

    init {
        viewModelScope.launch { client.access.keepUpdated() }
        viewModelScope.launch { links.deliver(client.pending) }
        // 登录后一直运行，退出时停下。没有启用推送时什么都不做
        viewModelScope.launch { client.session.map { it != null }.distinctUntilChanged().collectLatest { if (it) client.push.run() } }
        // 断网时退出登录的，启动和网络恢复后补上解绑
        viewModelScope.launch { network.recovered().onStart { emit(Unit) }.collect { client.push.retryUnbind() } }
    }
}
