package com.mqttsnet.thinglinks.feature.tenant

import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.testing.ServerTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TenantViewModelTest : ServerTest() {
    @Test
    fun noTenant() = test {
        val client = client(Session("t", "r"))
        val model = NoTenantViewModel(client)
        replies["GET /oauth/anyone/findCompanyDept"] = ok("""{"tenantList":[{"id":"6","name":"停用","state":false}]}""")
        model.refresh()
        model.submission.idle()
        assertTrue(model.waiting.value)
        assertNull(client.session.value?.tenantId)
        replies["GET /oauth/anyone/findCompanyDept"] = ok("""{"tenantList":[{"id":"6","name":"停用","state":false},{"id":"7","name":"可用"}]}""")
        replies["PUT /oauth/anyone/switchTenantAndOrg"] = ok("""{"token":"n","refreshToken":"r2","tenantId":"7"}""")
        model.refresh()
        model.submission.idle()
        assertEquals("7", client.session.value?.tenantId)
        model.signOut()
        model.submission.idle()
        assertNull(client.session.value)
    }

    @Test
    fun joinSearchIsDebounced() = test {
        replies["GET /system/anyone/joinableTenants"] = ok("""[{"id":"8","name":"示例园区"}]""")
        val model = JoinTenantViewModel(client(Session("t", "r")))
        model.search("a")
        model.search("ab")
        model.search("abc")
        model.tenants.settled()
        assertEquals(1, calls.size)
        assertContains(calls[0], "keyword=abc")
    }
}
