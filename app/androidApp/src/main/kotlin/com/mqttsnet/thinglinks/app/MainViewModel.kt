package com.mqttsnet.thinglinks.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.ui.Submission

class MainViewModel(private val client: ThingLinks) : ViewModel() {
    val access = client.access.state
    val submission = Submission(viewModelScope)

    /** 已有结果时失败了界面不会变，所以要提示；没有结果时页面本身会显示原因 */
    fun reload() = submission.launch(RELOAD) {
        val error = client.access.load()
        if (error != null && access.value is AccessState.Ready) throw error
    }

    fun signOut() = submission.launch(SIGN_OUT) { client.auth.signOut() }

    companion object {
        const val RELOAD = "reload"
        const val SIGN_OUT = "signOut"
    }
}
