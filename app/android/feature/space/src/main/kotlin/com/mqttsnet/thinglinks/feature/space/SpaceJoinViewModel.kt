package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Submission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SpaceJoinViewModel(private val client: ThingLinks) : ViewModel() {
    val submission = Submission(viewModelScope)
    private val mutableToken = MutableStateFlow("")
    val token = mutableToken.asStateFlow()
    private val mutableJoined = MutableStateFlow<String?>(null)

    /** 已经加入的空间编号 */
    val joined = mutableJoined.asStateFlow()

    fun setToken(token: String) {
        mutableToken.value = token
    }

    fun join() = submission.launch { mutableJoined.value = client.spaces.acceptInvitation(token.value) }
}
