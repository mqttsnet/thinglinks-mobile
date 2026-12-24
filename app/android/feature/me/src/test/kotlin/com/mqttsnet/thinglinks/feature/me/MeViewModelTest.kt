package com.mqttsnet.thinglinks.feature.me

import com.mqttsnet.thinglinks.testing.ServerTest
import com.mqttsnet.thinglinks.ui.LoadState
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals

class MeViewModelTest : ServerTest() {
    @Test
    fun me() = test {
        replies["GET /oauth/anyone/getUserInfoById"] = ok("""{"id":"1","nickName":"小禾","mobile":"13800000000"}""")
        replies["GET /oauth/anyone/findCompanyDept"] = ok("""{"tenantList":[{"id":"1","name":"示例企业"}]}""")
        val me = MeViewModel(client())
        me.me.load()
        assertEquals("示例企业", (me.me.settled() as LoadState.Loaded).value.tenantName)
        replies["GET /oauth/anyone/findCompanyDept"] = 200 to "oops"
        me.me.load()
        me.me.state.first { it is LoadState.Failed }
    }

    @Test
    fun totals() = test {
        replies["GET /mobile/space"] = ok("""[{"id":"11","spaceName":"A","deviceCount":3},{"id":"12","spaceName":"B","deviceCount":4}]""")
        val model = MeViewModel(client())
        model.totals.load()
        assertEquals(2 to 7, model.totals.value().run { spaces to devices })
    }
}
