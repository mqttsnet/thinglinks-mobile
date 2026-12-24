package com.mqttsnet.thinglinks.app

import androidx.lifecycle.ViewModelStore
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.NetworkMonitor
import com.mqttsnet.thinglinks.feature.open.NotificationConfirmer
import com.mqttsnet.thinglinks.feature.open.NotificationTarget
import com.mqttsnet.thinglinks.feature.open.OpenStep
import com.mqttsnet.thinglinks.feature.open.OpenTarget
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode
import com.mqttsnet.thinglinks.feature.version.SkippedVersionStore
import com.mqttsnet.thinglinks.feature.version.VersionChecker
import com.mqttsnet.thinglinks.testing.ServerTest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.assertIs
import kotlin.test.assertNull

/** 扫码、链接、通知要打开的目标，从登录、切换企业一直走到打开 */
abstract class OpenFlowTest : ServerTest() {
    protected class Confirmer(var answer: suspend () -> Boolean = { true }) : NotificationConfirmer {
        var asked = 0

        override suspend fun isMine(target: NotificationTarget): Boolean {
            asked++
            return answer()
        }
    }

    private object NothingSkipped : SkippedVersionStore {
        override fun load(): String? = null

        override fun save(version: String) = Unit
    }

    protected class Network : NetworkMonitor {
        override val online = MutableStateFlow(true)
    }

    protected val links = LinkInbox()
    protected val network = Network()
    protected val stores = mutableListOf<ViewModelStore>()

    protected fun root(client: ThingLinks) = RootViewModel(client, links, VersionChecker("1.0.0", null, NothingSkipped), network).also { model ->
        stores += ViewModelStore().apply { put("root", model) }
    }

    /** 当前企业是 1，[there] 是另一家 */
    protected val here = """{"id":"1","name":"示例企业"}"""
    protected val there = """{"id":"8","name":"示例园区"}"""
    protected val switched = ok("""{"token":"n","refreshToken":"r2","tenantId":"8"}""")

    protected fun notice(id: String = "91", tenant: String = "8") = "thinglinks://notice?v=1&id=$id&tenantId=$tenant&bindingId=b&type=alarm"

    protected fun invitation(tenant: String = "8") = OpenTarget.Invitation(SpaceInvitationCode(tenant, "t-1"))

    protected fun mine(vararg tenants: String) {
        replies["GET /oauth/anyone/findCompanyDept"] = ok("""{"tenantList":[${tenants.joinToString(",")}]}""")
    }

    protected suspend fun TargetOpener.notice() = withTimeout(3_000) { notices.first() }

    protected suspend fun TargetOpener.quiet() = assertNull(withTimeoutOrNull(150) { notices.first() })

    protected suspend fun TargetOpener.tenant() = assertIs<OpenPrompt.Tenant>(withTimeout(3_000) { prompt.first { it != null } })

    protected suspend fun ThingLinks.step(step: OpenStep?) = withTimeout(3_000) { pending.current.first { it?.step == step } }

    @BeforeTest
    fun prepareTenants() {
        resources("mobile:home")
        replies["PUT /oauth/anyone/switchTenantAndOrg"] = switched
        mine(here, there)
    }

    @AfterTest
    fun closeActivities() = stores.forEach { it.clear() }
}
