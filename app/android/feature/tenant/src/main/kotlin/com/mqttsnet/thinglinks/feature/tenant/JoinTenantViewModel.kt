package com.mqttsnet.thinglinks.feature.tenant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 加入成功后由根页面切换，这里不跳转 */
class JoinTenantViewModel(private val client: ThingLinks) : ViewModel() {
    private val mutableKeyword = MutableStateFlow("")
    val keyword = mutableKeyword.asStateFlow()
    val tenants = Loader(viewModelScope) { client.tenants.joinable(keyword.value) }
    val submission = Submission(viewModelScope)
    private var typing: Job? = null

    fun search(text: String) {
        mutableKeyword.value = text
        typing?.cancel()
        typing = viewModelScope.launch {
            delay(300.milliseconds)
            tenants.load()
        }
    }

    fun join(id: String) = submission.launch { client.tenants.join(id) }
}
