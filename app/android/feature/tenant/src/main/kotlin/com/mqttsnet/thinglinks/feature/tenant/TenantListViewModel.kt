package com.mqttsnet.thinglinks.feature.tenant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission

/** 切换成功后由根页面重建，这里不跳转 */
class TenantListViewModel(private val client: ThingLinks) : ViewModel() {
    val currentId = client.session.value?.tenantId
    val tenants = Loader(viewModelScope) { client.tenants.mine() }
    val submission = Submission(viewModelScope)

    fun enter(id: String) {
        if (id != currentId) submission.launch { client.tenants.enter(id) }
    }

    fun setDefault(id: String) = submission.launch {
        client.tenants.setDefault(id)
        tenants.load()
    }
}
