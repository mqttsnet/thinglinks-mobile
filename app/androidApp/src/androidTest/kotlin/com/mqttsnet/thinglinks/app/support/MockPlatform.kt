package com.mqttsnet.thinglinks.app.support

import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.json.JSONArray
import org.json.JSONObject
import java.net.InetAddress

/** 模拟的平台：一个还没有加入企业的新用户，两家可以加入的企业，企业里有一个空间。只监听手机自己 */
class MockPlatform : Dispatcher() {
    private val joined = mutableListOf<String>()
    private var current: String? = null
    private val server = MockWebServer().also {
        it.dispatcher = this
        it.start(InetAddress.getByName("127.0.0.1"), 0)
    }
    val url = "http://127.0.0.1:${server.port}/api"

    /** 收到的请求，例如 `GET /mobile/space en-US`，最后是界面语言 */
    val requests = mutableListOf<String>()

    @Synchronized
    override fun dispatch(request: RecordedRequest): MockResponse {
        val path = request.url.encodedPath.removePrefix("/api")
        requests += "${request.method} $path ${request.headers["Locale"]}"
        val reply = try {
            JSONObject().put("code", 0).put("data", answer(request, path) ?: JSONObject.NULL)
        } catch (refusal: IllegalArgumentException) {
            JSONObject().put("code", 400).put("msg", refusal.message)
        }
        return MockResponse.Builder().addHeader("Content-Type", "application/json").body(reply.toString()).build()
    }

    private fun answer(request: RecordedRequest, path: String): Any? = when ("${request.method} $path") {
        "GET /oauth/anyTenant/sendSmsCode", "POST /oauth/anyUser/logout" -> true
        "POST /oauth/anyTenant/login" -> {
            val code = JSONObject(request.body?.utf8().orEmpty()).getString("code")
            if (code == CODE) session() else throw IllegalArgumentException("验证码不正确")
        }
        "GET /oauth/anyone/findCompanyDept" -> JSONObject().put("tenantList", JSONArray(joined.map(::tenant)))
        "GET /system/anyone/joinableTenants" -> JSONArray((TENANTS.keys - joined).map(::tenant))
        "POST /base/anyone/joinTenant" -> joined.add(request.url.queryParameter("tenantId")!!)
        "PUT /oauth/anyone/switchTenantAndOrg" -> {
            current = request.url.queryParameter("tenantId")
            session()
        }
        "GET /oauth/anyone/getUserInfoById" -> JSONObject("""{"id":"1","nickName":"小禾","mobile":"13800000000"}""")
        "GET /mobile/anyone/bootstrap" -> JSONObject().put("resources", JSONArray(RESOURCES))
        "GET /oauth/anyone/visible/resource" -> JSONObject().put("routerList", JSONArray(MENUS))
        "GET /mobile/space" -> JSONArray("[$SPACE]")
        "GET /mobile/space/11" -> JSONObject(DETAIL)
        "GET /mobile/space/11/favorites" -> JSONArray("[$SENSOR,$GATEWAY]")
        "GET /mobile/space/11/invitations" -> JSONArray()
        "POST /mobile/space/11/invitations" -> JSONObject("""{"id":"31","scene":"spaceInvitation","tenantId":"8","token":"3f9c2b7a51e84d0c","expireTime":"2099-12-31 20:00:00"}""")
        "GET /mobile/space/11/devices/gw-1/children" -> JSONArray("[$METER]")
        "GET /mobile/space/11/bindable-devices" -> JSONObject("""{"total":"1","size":"20","current":"1","records":[${device("p-1", "备用传感器", status = 0)}]}""")
        "GET /mobile/anyone/spaceInvitation" -> JSONObject("""{"spaceName":"泵房","inviterNickName":"站长","memberType":0,"expireTime":"2099-12-31 20:00:00"}""")
        else -> throw IllegalArgumentException("模拟服务没有这个接口：${request.method} $path")
    }

    private fun session() = JSONObject().put("token", "t-$current").put("refreshToken", "r").put("tenantId", current ?: JSONObject.NULL)

    private fun tenant(id: String) = JSONObject().put("id", id).put("name", TENANTS[id]).put("isDefault", id == joined.firstOrNull()).put("state", true).put("employeeState", true)

    companion object {
        const val CODE = "123456"
        const val TENANT = "青禾农业"
        const val OTHER_TENANT = "示例园区"
        const val SPACE_NAME = "青禾示范园"
        const val SENSOR_NAME = "一号温室温湿度"
        const val GATEWAY_NAME = "泵房网关"

        private val TENANTS = mapOf("8" to TENANT, "9" to OTHER_TENANT)
        private val RESOURCES = listOf("home", "device", "alarm", "space", "space:add", "space:edit", "space:member", "space:bind", "space:unbind").map { "mobile:$it" }
        private val MENUS = listOf("home" to "首页", "device" to "设备", "alarm" to "告警", "space" to "空间").map { (code, name) ->
            JSONObject().put("code", "mobile:$code").put("name", name).put("openWith", "01")
        }
        private val SENSOR = device("d1", SENSOR_NAME, status = 1, more = ""","roomId":"21"""")
        private val GATEWAY = device("gw-1", GATEWAY_NAME, status = 1, more = ""","nodeType":1""")
        private val METER = device("sub-1", "主泵电流", status = 2, more = ""","nodeType":2,"followsGateway":true,"gatewayIdentification":"gw-1"""")
        private const val SPACE = """{"id":"11","spaceName":"$SPACE_NAME","fullName":"一号路 8 号","memberType":2,"memberCount":3,"deviceCount":3}"""
        private val DETAIL = """
            {"id":"11","spaceName":"$SPACE_NAME","fullName":"一号路 8 号","memberType":2,"rooms":[{"id":"21","roomName":"一号温室"}],"devices":[$SENSOR,$GATEWAY,$METER],
            "members":[{"userId":"1","nickName":"小禾","memberType":2},{"userId":"2","nickName":"阿泽","memberType":1},{"userId":"3","nickName":"小星","memberType":0}]}
        """

        private fun device(id: String, name: String, status: Int, more: String = "") =
            """{"deviceIdentification":"$id","deviceName":"$name","productName":"温湿度传感器","connectStatus":$status$more}"""
    }
}
