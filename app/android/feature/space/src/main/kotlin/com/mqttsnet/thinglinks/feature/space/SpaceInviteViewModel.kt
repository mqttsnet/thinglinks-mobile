package com.mqttsnet.thinglinks.feature.space

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class InviteExpiry(val minutes: Int, @StringRes val label: Int) {
    Minutes30(30, R.string.space_invite_expire_minutes30),
    Hours2(120, R.string.space_invite_expire_hours2),
    Hours24(1440, R.string.space_invite_expire_hours24),
}

/** 过了所选时长就算失效。[createdAt] 是生成时的本机时间，服务端时间和本机可能不同，所以不解析它 */
fun inviteExpired(createdAt: Long, minutes: Int, now: Long): Boolean = now - createdAt >= minutes * 60_000L

data class InviteState(
    val admin: Boolean = false,
    val expiry: InviteExpiry = InviteExpiry.Minutes30,
    /** 改了角色或有效期就清空，避免和显示的选项对不上 */
    val invitation: SpaceInvitation? = null,
    val expired: Boolean = false,
)

/** @param now 本机时间，毫秒 */
class SpaceInviteViewModel(private val client: ThingLinks, private val id: String, private val now: () -> Long = System::currentTimeMillis) : ViewModel() {
    val access = client.access.state
    private val mutableState = MutableStateFlow(InviteState())
    val state = mutableState.asStateFlow()
    private var createdAt = 0L

    /** 空间名称，以及能不能邀请管理员 */
    val detail = Loader(viewModelScope) { client.spaces.detail(id) }
    val submission = Submission(viewModelScope) { error ->
        // 刚被取消了所有者身份，不能再邀请管理员
        if (error.spaceError == SpaceError.ROLE) mutableState.update { it.copy(admin = false) }
        detail.handleSpaceError(error)
    }

    init {
        detail.load()
    }

    fun setAdmin(admin: Boolean) = mutableState.update { if (it.admin == admin) it else InviteState(admin, it.expiry) }

    fun setExpiry(expiry: InviteExpiry) = mutableState.update { if (it.expiry == expiry) it else InviteState(it.admin, expiry) }

    fun create() = submission.launch(CREATE) {
        val options = state.value
        // 从发出请求时算起，宁可早一点失效
        val started = now()
        val invitation = client.spaces.invite(id, options.admin, options.expiry.minutes)
        // 等待时改了选项，这个邀请就不显示了
        if (mutableState.compareAndSet(options, options.copy(invitation = invitation, expired = false))) createdAt = started
    }

    /** 界面显示二维码时定时调用。返回是不是已经失效 */
    fun checkExpired(): Boolean {
        mutableState.update { if (it.invitation == null) it else it.copy(expired = inviteExpired(createdAt, it.expiry.minutes, now())) }
        return state.value.expired
    }

    fun revoke() {
        val invitation = state.value.invitation ?: return
        submission.launch(REVOKE) {
            client.spaces.revokeInvitation(id, invitation.id)
            mutableState.update { InviteState(it.admin, it.expiry) }
        }
    }

    companion object {
        const val CREATE = "create"
        const val REVOKE = "revoke"
    }
}
