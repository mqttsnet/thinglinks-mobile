package com.mqttsnet.thinglinks.feature.me

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.user.User
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

data class Me(val user: User, val tenantName: String?)

class MeViewModel(private val client: ThingLinks) : ViewModel() {
    val me = Loader(viewModelScope) {
        coroutineScope {
            val user = async { client.users.me() }
            val tenants = async { client.tenants.mine() }
            Me(user.await(), tenants.await().find { it.id == client.session.value?.tenantId }?.name)
        }
    }
    val access = client.access.state
    val submission = Submission(viewModelScope)

    /** 已有结果时失败了界面不会变，所以要提示 */
    fun reloadAccess() = submission.launch(RELOAD) { client.access.load()?.let { throw it } }

    fun signOut() = submission.launch(SIGN_OUT) { client.auth.signOut() }

    companion object {
        const val RELOAD = "reload"
        const val SIGN_OUT = "signOut"
    }
}
