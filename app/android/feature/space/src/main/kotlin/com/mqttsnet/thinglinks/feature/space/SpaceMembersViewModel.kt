package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError

class SpaceMembersViewModel(private val client: ThingLinks, private val id: String) : ViewModel() {
    val access = client.access.state
    private var myId: String? = null
    val content = Loader(viewModelScope) {
        val me = myId ?: client.users.me().id.also { myId = it }
        SpaceContent(client.spaces.detail(id), me)
    }

    /** 还没使用的邀请，管理员以上才能看，由页面在确认身份后加载 */
    val invitations = Loader(viewModelScope) { client.spaces.invitations(id) }
    val submission = Submission(viewModelScope, content::handleSpaceError)

    fun setAdmin(userId: String, admin: Boolean) = submission.launch {
        client.spaces.setAdmin(id, userId, admin)
        content.load()
    }

    fun removeMember(userId: String) = submission.launch {
        client.spaces.removeMember(id, userId)
        content.load()
    }

    fun revoke(invitationId: String) = submission.launch(REVOKE) {
        client.spaces.revokeInvitation(id, invitationId)
        invitations.load()
    }

    companion object {
        const val REVOKE = "revoke"
    }
}
