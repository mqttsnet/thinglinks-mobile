import Foundation

/// 模拟的平台：一个还没有加入企业的新用户，一家可以加入的企业，企业里有一个空间
final class MockBackend: @unchecked Sendable {
    static let code = "123456"
    static let tenant = "青禾农业"
    static let space = "青禾示范园"

    private let lock = NSLock()
    private var tenant: String?
    private var joined = false

    func handle(_ request: MockServer.Request) throws -> Any {
        lock.lock()
        defer { lock.unlock() }
        switch (request.method, request.path) {
        case ("POST", "/oauth/anyTenant/login"):
            guard request.body["code"] as? String == Self.code else { throw MockError(message: "验证码不正确") }
            return session
        case (_, "/oauth/anyTenant/sendSmsCode"), (_, "/oauth/anyUser/logout"), (_, "/base/anyone/updateDefaultTenant"): return true
        case (_, "/oauth/anyone/findCompanyDept"): return ["tenantList": joined ? [company] : []]
        case (_, "/system/anyone/joinableTenants"): return joined ? [] : [["id": "8", "name": Self.tenant, "describe": "温室、灌溉和泵房设备"]]
        case (_, "/base/anyone/joinTenant"):
            joined = true
            return true
        case (_, "/oauth/anyone/switchTenantAndOrg"):
            tenant = request.query["tenantId"]
            return session
        case (_, "/oauth/anyone/getUserInfoById"): return ["id": "1", "nickName": "小禾", "mobile": "13800000000"]
        case (_, "/mobile/anyone/bootstrap"): return ["resources": Self.resources]
        case (_, "/oauth/anyone/visible/resource"): return ["routerList": menus]
        case ("GET", "/mobile/space"):
            return [["id": "11", "spaceName": Self.space, "fullName": "一号路 8 号", "memberType": 2, "memberCount": 3, "deviceCount": devices.count]]
        case ("GET", "/mobile/space/11"): return detail
        case ("GET", "/mobile/space/11/favorites"): return Array(devices.prefix(2))
        case ("GET", "/mobile/space/11/invitations"): return []
        case ("GET", "/mobile/space/11/devices/gw-1/children"): return [devices[2]]
        case ("GET", "/mobile/space/11/bindable-devices"):
            return ["records": [device("p-1", "备用传感器", status: 0)], "total": "1", "size": "20", "current": "1"]
        case ("POST", "/mobile/space/11/invitations"):
            return ["id": "31", "scene": "spaceInvitation", "tenantId": "8", "token": "3f9c2b7a51e84d0c", "expireTime": "2099-12-31 20:00:00"]
        default: throw MockError(message: "没有这个接口：\(request.method) \(request.path)")
        }
    }

    private var session: [String: Any] { ["token": "t", "refreshToken": "r", "tenantId": tenant ?? NSNull()] }
    private var company: [String: Any] { ["id": "8", "name": Self.tenant, "isDefault": true, "state": true, "employeeState": true] }

    private static let resources = [
        "mobile:home", "mobile:device", "mobile:alarm", "mobile:space", "mobile:space:add", "mobile:space:edit", "mobile:space:member", "mobile:space:bind", "mobile:space:unbind",
    ]
    private let menus = [("mobile:home", "首页"), ("mobile:device", "设备"), ("mobile:alarm", "告警"), ("mobile:space", "空间")].map {
        ["code": $0, "name": $1, "openWith": "01", "meta": ["title": $1, "icon": "", "hideMenu": false]] as [String: Any]
    }
    private var devices: [[String: Any]] {
        [
            device("d1", "一号温室温湿度", status: 1, room: "21"),
            device("gw-1", "泵房网关", status: 1, node: 1),
            device("sub-1", "主泵电流", status: 2, node: 2, gateway: "gw-1"),
        ]
    }

    private var detail: [String: Any] {
        [
            "id": "11", "spaceName": Self.space, "fullName": "一号路 8 号", "remark": "", "memberType": 2, "rooms": [["id": "21", "roomName": "一号温室"]], "devices": devices,
            "members": [("1", "小禾", 2), ("2", "阿泽", 1), ("3", "小星", 0)].map { ["userId": $0, "nickName": $1, "memberType": $2] as [String: Any] },
        ]
    }

    private func device(_ id: String, _ name: String, status: Int, node: Int = 0, room: String? = nil, gateway: String? = nil) -> [String: Any] {
        [
            "deviceIdentification": id, "deviceName": name, "productName": "温湿度传感器", "nodeType": node, "connectStatus": status, "deviceAlias": NSNull(),
            "roomId": room ?? NSNull(), "followsGateway": gateway != nil, "gatewayIdentification": gateway ?? NSNull(),
        ]
    }
}
