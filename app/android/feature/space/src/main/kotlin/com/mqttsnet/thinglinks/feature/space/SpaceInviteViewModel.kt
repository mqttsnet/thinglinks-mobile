package com.mqttsnet.thinglinks.feature.space

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class InviteExpiry(val minutes: Int, @StringRes val label: Int) {
    Minutes30(30, R.string.space_invite_expire_minutes30),
    Hours2(120, R.string.space_invite_expire_hours2),
    Hours24(1440, R.string.space_invite_expire_hours24),
}

data class InviteState(
    val admin: Boolean = false,
    val expiry: InviteExpiry = InviteExpiry.Minutes30,
    /** 改了角色或有效期就清空，避免和显示的选项对不上 */
    val invitation: SpaceInvitation? = null,
)

class SpaceInviteViewModel(private val client: ThingLinks, private val id: String) : ViewModel() {
    val access = client.access.state
    private val mutableState = MutableStateFlow(InviteState())
    val state = mutableState.asStateFlow()

    /** 能不能邀请管理员，取决于我在空间里的角色 */
    val detail = Loader(viewModelScope) { client.spaces.detail(id) }
    val submission = Submission(viewModelScope) { error ->
        // 刚被取消了所有者身份，不能再邀请管理员
        if (error.spaceError == SpaceError.ROLE) mutableState.update { it.copy(admin = false) }
        detail.handleSpaceError(error)
    }

    init {
        detail.load()
    }

    fun setAdmin(admin: Boolean) = mutableState.update { if (it.admin == admin) it else it.copy(admin = admin, invitation = null) }

    fun setExpiry(expiry: InviteExpiry) = mutableState.update { if (it.expiry == expiry) it else it.copy(expiry = expiry, invitation = null) }

    fun create() = submission.launch {
        val options = state.value
        val invitation = client.spaces.invite(id, options.admin, options.expiry.minutes)
        // 等待时改了选项，这个邀请码就不显示了
        mutableState.compareAndSet(options, options.copy(invitation = invitation))
    }
}
