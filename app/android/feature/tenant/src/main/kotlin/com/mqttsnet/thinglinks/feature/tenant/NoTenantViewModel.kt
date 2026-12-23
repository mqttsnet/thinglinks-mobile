package com.mqttsnet.thinglinks.feature.tenant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Submission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class NoTenantViewModel(private val client: ThingLinks) : ViewModel() {
    val submission = Submission(viewModelScope)
    private val mutableWaiting = MutableStateFlow(false)

    /** 刷新过，但还没有企业添加我 */
    val waiting = mutableWaiting.asStateFlow()

    /** 管理员可能已经添加了我，有可用的企业就直接进入 */
    fun refresh() = submission.launch(REFRESH) {
        val tenant = client.tenants.mine().firstOrNull { it.available }
        mutableWaiting.value = tenant == null
        if (tenant != null) client.tenants.enter(tenant.id)
    }

    fun signOut() = submission.launch(SIGN_OUT) { client.auth.signOut() }

    companion object {
        const val REFRESH = "refresh"
        const val SIGN_OUT = "signOut"
    }
}
