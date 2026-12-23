package com.mqttsnet.thinglinks.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Submission

class MainViewModel(private val client: ThingLinks) : ViewModel() {
    val access = client.access.state
    val submission = Submission(viewModelScope)

    fun reload() = submission.launch(RELOAD) { client.access.load() }

    fun signOut() = submission.launch(SIGN_OUT) { client.auth.signOut() }

    companion object {
        const val RELOAD = "reload"
        const val SIGN_OUT = "signOut"
    }
}
