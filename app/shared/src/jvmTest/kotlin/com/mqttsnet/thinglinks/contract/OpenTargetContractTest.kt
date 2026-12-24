package com.mqttsnet.thinglinks.contract

import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.menu.Menus
import com.mqttsnet.thinglinks.feature.open.NotificationTarget
import com.mqttsnet.thinglinks.feature.open.NotificationType
import com.mqttsnet.thinglinks.feature.open.OpenTarget
import com.mqttsnet.thinglinks.feature.open.PendingTarget
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals

/** 扫码、链接、通知的共用规则 */
class OpenTargetContractTest {
    @Serializable
    private data class Target(val type: String, val tenantId: String? = null, val value: String? = null, val notificationType: String? = null)

    @Serializable
    private data class ParseCase(val name: String, val text: String, val target: Target?)

    @Test
    fun parses() = contractCases<ParseCase>("open-targets.json").forEach { case ->
        val actual = when (val target = OpenTarget.parse(case.text)) {
            is OpenTarget.Invitation -> Target("invitation", target.tenantId, target.code.token)
            is OpenTarget.DeviceClaim -> Target("device-claim", target.tenantId, target.code)
            is OpenTarget.Notification -> Target("notification", target.tenantId, target.notification.id, target.notification.type.code)
            OpenTarget.Messages -> Target("messages")
            null -> null
        }
        assertEquals(case.target, actual, case.name)
    }

    @Serializable
    private data class SignedIn(val tenantId: String?)

    @Serializable
    private data class PendingCase(val name: String, val session: SignedIn?, val events: List<List<String>>, val steps: List<String?>)

    private fun target(event: List<String>) = when (event[1]) {
        "notification" -> OpenTarget.Notification(NotificationTarget("91", event[2], "b", NotificationType.ALARM))
        "invitation" -> OpenTarget.Invitation(SpaceInvitationCode(event[2], "t"))
        else -> OpenTarget.Messages
    }

    @Test
    fun waitsForEachStep() = contractCases<PendingCase>("pending-target.json").forEach { case ->
        val pending = PendingTarget(case.session?.let { Session("t", "r", it.tenantId) })
        val steps = case.events.map { event ->
            when (event[0]) {
                "offer" -> pending.offer(target(event))
                "confirm" -> pending.confirm()
                "clear" -> pending.clear()
                "take" -> pending.take()
                "access" -> pending.onAccess(AccessState.Ready(Access(emptySet()), Menus(emptyList(), emptyList())))
                "sign-in", "tenant" -> pending.onSession(Session("t2", "r2", event[1]), expired = false)
                "sign-out" -> pending.onSession(null, expired = false)
                "expire" -> pending.onSession(null, expired = true)
            }
            pending.current.value?.step?.name?.lowercase()?.replace('_', '-')
        }
        assertEquals(case.steps, steps, case.name)
    }
}
