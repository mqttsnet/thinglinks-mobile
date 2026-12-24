package com.mqttsnet.thinglinks.feature.space

/** 服务端返回的空间详情，我是 [role]：0 成员、1 管理员、2 所有者 */
internal fun spaceJson(id: String = "11", role: Int = 2, rooms: String = "[]", devices: String = "[]") = """
    {"id":"$id","spaceName":"示范园","fullName":"一号路","remark":null,"memberType":$role,"rooms":$rooms,"devices":$devices,
    "members":[{"userId":"1","nickName":"小禾","memberType":2},{"userId":"2","nickName":"阿泽","memberType":0}]}
"""

/** @param more 其他字段，以逗号开头 */
internal fun deviceJson(id: String, more: String = "") = """{"deviceIdentification":"$id","connectStatus":1$more}"""

internal const val ROOMS = """[{"id":"r1","roomName":"温室"},{"id":"r2","roomName":"泵房"},{"id":"r3","roomName":"配电间"}]"""
