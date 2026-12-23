package com.mqttsnet.thinglinks.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** 跟随 Activity，切换企业和旋转屏幕时都不重建，权限只有一处在更新 */
class RootViewModel(client: ThingLinks) : ViewModel() {
    /** 还没打开的空间邀请。换企业会重建整个界面，靠它在新企业里接着打开。只存内存，不写磁盘和日志 */
    val invitation = MutableStateFlow<SpaceInvitationCode?>(null)

    init {
        viewModelScope.launch { client.access.keepUpdated() }
        // 退出登录后，别人再登录不能看到上一个人的邀请
        viewModelScope.launch { client.session.collect { if (it == null) invitation.value = null } }
    }
}
