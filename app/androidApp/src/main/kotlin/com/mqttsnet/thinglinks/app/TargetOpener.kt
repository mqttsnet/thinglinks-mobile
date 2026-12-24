package com.mqttsnet.thinglinks.app

import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.open.NotificationCheck
import com.mqttsnet.thinglinks.feature.open.OpenStep
import com.mqttsnet.thinglinks.feature.open.OpenTarget
import com.mqttsnet.thinglinks.feature.open.Pending
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode
import com.mqttsnet.thinglinks.feature.tenant.TenantStep
import com.mqttsnet.thinglinks.ui.UnsavedChanges
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 打开扫码、链接、通知带来的目标。只有这里读取 `client.pending`，否则会重复打开。
 *
 * 跟随 Activity 的 ViewModel，旋转屏幕、换企业重建界面时都不中断。界面只负责显示 [prompt]、[notices]、[invitation]。
 */
class TargetOpener(private val client: ThingLinks, scope: CoroutineScope, private val unsaved: UnsavedChanges) {
    private val pending = client.pending
    private val mutablePrompt = MutableStateFlow<OpenPrompt?>(null)
    val prompt = mutablePrompt.asStateFlow()

    private val messages = Channel<OpenNotice>(Channel.CONFLATED)
    val notices = messages.receiveAsFlow()

    /** 可以打开的邀请，由预览页用 [takeInvitation] 取走。只放在内存里，不写进路由，路由会被系统存到磁盘 */
    private val mutableInvitation = MutableStateFlow<SpaceInvitationCode?>(null)
    val invitation = mutableInvitation.asStateFlow()

    init {
        scope.launch { pending.current.collectLatest { if (it != null) handle(it) } }
        // 还没打开就退出登录或换了企业，不能留给下一个登录的人
        scope.launch { client.session.collect { session -> if (session?.tenantId != invitation.value?.tenantId) mutableInvitation.value = null } }
    }

    fun takeInvitation(): SpaceInvitationCode? = mutableInvitation.getAndUpdate { null }

    /** 用户不想打开了 */
    fun cancel() = pending.clear()

    private suspend fun handle(current: Pending) {
        // 还不能添加设备，登录后就直接说明，不让用户白白切换或加入企业
        if (current.target is OpenTarget.DeviceClaim && current.step != OpenStep.SIGN_IN) return current.stop(OpenNotice.DeviceClaimSoon)
        try {
            when (current.step) {
                // 登录页和加载权限的页面本来就在，等着就行
                OpenStep.SIGN_IN, OpenStep.WAIT_ACCESS -> Unit
                OpenStep.CONFIRM -> confirm(current)
                OpenStep.ENTER_TENANT -> enterTenant(current, current.target.tenantId ?: return)
                OpenStep.OPEN -> open()
            }
        } catch (error: ApiException) {
            current.stop(OpenNotice.Failed(error.message))
        } finally {
            mutablePrompt.value = null
        }
    }

    private suspend fun confirm(current: Pending) {
        val target = current.target as? OpenTarget.Notification ?: return pending.confirm()
        when (client.checkNotification(target.notification)) {
            NotificationCheck.MINE -> if (current.latest) pending.confirm()
            NotificationCheck.NOT_MINE -> current.stop(OpenNotice.NotMine)
            NotificationCheck.UNSUPPORTED -> current.stop(OpenNotice.MessagesSoon)
        }
    }

    private suspend fun enterTenant(current: Pending, tenant: String) {
        if (unsaved.any) askToLeave()
        if (current.target is OpenTarget.Notification) switchTo(current, tenant) else askToEnter(tenant)
    }

    /** 平台已经确认通知是本人的，不用再问 */
    private suspend fun switchTo(current: Pending, tenant: String) {
        val entry = client.tenants.entryTo(tenant)
        when (entry.step) {
            TenantStep.NONE -> Unit
            // 登录态一变，目标就进入下一步，这里随即被取消。不受取消影响，才能提示出来
            TenantStep.SWITCH -> withContext(NonCancellable) {
                client.tenants.enter(tenant)
                messages.trySend(OpenNotice.TenantSwitched(entry.name))
            }
            TenantStep.DISABLED -> current.stop(OpenNotice.TenantDisabled(entry.name))
            TenantStep.JOIN -> current.stop(OpenNotice.TenantLeft)
        }
    }

    private suspend fun askToEnter(tenant: String): Unit = coroutineScope {
        mutablePrompt.value = OpenPrompt.Tenant(client, this, tenant)
        awaitCancellation()
    }

    private suspend fun askToLeave() {
        val answer = CompletableDeferred<Unit>()
        mutablePrompt.value = OpenPrompt.Discard { answer.complete(Unit) }
        answer.await()
        mutablePrompt.value = null
    }

    private fun open() {
        when (val target = pending.take()) {
            is OpenTarget.Invitation -> mutableInvitation.value = target.code
            is OpenTarget.Notification, OpenTarget.Messages -> messages.trySend(OpenNotice.MessagesSoon)
            is OpenTarget.DeviceClaim, null -> Unit
        }
    }

    /** 等待时可能已经换了目标，这时不能动新的 */
    private val Pending.latest get() = pending.current.value == this

    private fun Pending.stop(notice: OpenNotice) {
        if (!latest) return
        pending.clear()
        messages.trySend(notice)
    }
}
