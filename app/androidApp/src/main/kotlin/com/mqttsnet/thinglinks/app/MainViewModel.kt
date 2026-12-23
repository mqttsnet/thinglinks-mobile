package com.mqttsnet.thinglinks.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Submission
import kotlinx.coroutines.launch

class MainViewModel(private val client: ThingLinks) : ViewModel() {
    val access = client.access.state
    val submission = Submission(viewModelScope)

    fun reload() {
        viewModelScope.launch { client.access.load() }
    }

    fun signOut() = submission.launch { client.auth.signOut() }
}
