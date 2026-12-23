package com.mqttsnet.thinglinks.feature.open

import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.feature.access.AccessState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 打开目标之前还差哪一步，由界面完成 */
public enum class OpenStep {
    /** 等用户登录 */
    SIGN_IN,

    /** 请平台确认能不能打开，能就调用 [PendingTarget.confirm]，不能就说明原因并 [PendingTarget.clear] */
    CONFIRM,

    /** 切换或加入目标所属的企业 */
    ENTER_TENANT,

    /** 等新企业的权限加载 */
    WAIT_ACCESS,

    /** 可以打开了，用 [PendingTarget.take] 取走 */
    OPEN,
}

public data class Pending(val target: OpenTarget, val step: OpenStep)

/**
 * 暂存一个要打开的目标，扫码、链接、通知共用。登录和切换企业会重建整个界面，所以放在共享逻辑里。
 * 只存内存，不写磁盘和日志。规则由 contracts/cases/pending-target.json 约束。
 */
public class PendingTarget internal constructor(session: Session?) {
    private var target: OpenTarget? = null
    private var confirmed = false
    private var signedIn = session != null
    private var tenantId = session?.tenantId
    private var accessReady = false
    private val mutableCurrent = MutableStateFlow<Pending?>(null)
    public val current: StateFlow<Pending?> = mutableCurrent.asStateFlow()

    /** 同时只留一个，后来的替换之前的 */
    public fun offer(target: OpenTarget) {
        this.target = target
        confirmed = false
        publish()
    }

    public fun confirm() {
        confirmed = true
        publish()
    }

    /** 用户取消，或者打不开 */
    public fun clear() {
        target = null
        publish()
    }

    /** 还不能打开时返回 null */
    public fun take(): OpenTarget? = current.value?.takeIf { it.step == OpenStep.OPEN }?.target?.also { clear() }

    /** @param expired 登录过期，而不是用户自己退出 */
    internal fun onSession(session: Session?, expired: Boolean) {
        val previous = tenantId.takeIf { signedIn }
        val switched = signedIn && session != null && session.tenantId != previous
        when {
            // 很久没打开时，点通知后才发现登录过期，登录后还要接着打开；其他目标不能留给下一个登录的人
            session == null -> if (!(expired && target is OpenTarget.Notification)) target = null
            // 用户自己去了别的企业，不再打扰
            switched && target?.tenantId.let { it != null && it != session.tenantId } -> target = null
        }
        // 重新登录的可能是另一个人，要重新确认
        if (session == null) confirmed = false
        if (session == null || session.tenantId != previous) accessReady = false
        signedIn = session != null
        tenantId = session?.tenantId
        publish()
    }

    internal fun onAccess(state: AccessState) {
        accessReady = state is AccessState.Ready
        publish()
    }

    private fun publish() {
        mutableCurrent.value = target?.let { Pending(it, stepTo(it)) }
    }

    private fun stepTo(target: OpenTarget) = when {
        !signedIn -> OpenStep.SIGN_IN
        target.confirmsFirst && !confirmed -> OpenStep.CONFIRM
        target.tenantId.let { it != null && it != tenantId } -> OpenStep.ENTER_TENANT
        !accessReady -> OpenStep.WAIT_ACCESS
        else -> OpenStep.OPEN
    }
}
