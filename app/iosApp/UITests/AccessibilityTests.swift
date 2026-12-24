import XCTest

/// 用系统的无障碍审查逐页检查：读屏名称、角色、点击区域、文字截断、字号。对比度由单元测试按设计变量算
@MainActor
final class AccessibilityTests: XCTestCase {
    private var problems: [String] = []

    override func setUp() async throws {
        continueAfterFailure = false
        // 上一条测试中途失败时，不会恢复它改过的外观
        XCUIDevice.shared.appearance = .light
    }

    override func tearDown() async throws { XCUIDevice.shared.appearance = .light }

    func testChinese() throws { try walk(AppRobot(language: .chinese)) }

    func testEnglishInDark() throws {
        XCUIDevice.shared.appearance = .dark
        try walk(AppRobot(language: .english))
    }

    func testEnglishAtLargestText() throws {
        try walk(AppRobot(language: .english), arguments: ["-UIPreferredContentSizeCategoryName", "UICTContentSizeCategoryAccessibilityXXXL"])
    }

    private func walk(_ robot: AppRobot, arguments: [String] = []) throws {
        // 有协议地址时，“关于”里才有那两行
        robot.launch(arguments: arguments + ["-TLTermsURL", "https://example.com/terms", "-TLPrivacyURL", "https://example.com/privacy"])
        try audit(robot, "隐私")
        robot.requestCode()
        try audit(robot, "验证码")
        robot.enterCode()
        try audit(robot, "没有企业")
        robot.joinTenant()
        try home(robot)
        try spaces(robot)
        try me(robot)
        XCTAssertTrue(problems.isEmpty, "\n" + problems.joined(separator: "\n"))
    }

    private func home(_ robot: AppRobot) throws {
        XCTAssertTrue(robot.app.tabBars.firstMatch.waitForExistence(timeout: 10))
        try audit(robot, "首页")
        robot.tap("common.edit")
        try audit(robot, "编辑常用设备")
        robot.tap("common.close")
        robot.tap(containing: "泵房网关")
        try audit(robot, "设备")
        robot.tap("space.device.edit")
        try audit(robot, "设备名称和房间")
        robot.tap("common.close")
        robot.back()
        for (item, page) in [("space.join.title", "输入邀请码"), ("scan.title", "扫一扫")] {
            robot.tap("home.add")
            robot.tap(item)
            try audit(robot, page)
            robot.back()
        }
        robot.openTab("tab.device")
        try audit(robot, "设备列表")
        robot.openTab("tab.alarm")
        try audit(robot, "告警列表")
    }

    private func spaces(_ robot: AppRobot) throws {
        robot.openTab("tab.me")
        try audit(robot, "我的")
        robot.tap("me.spaces")
        try audit(robot, "空间列表")
        robot.tap("space.create.title")
        try audit(robot, "创建空间")
        robot.tap("common.close")
        robot.tap(containing: MockBackend.space)
        try audit(robot, "空间详情")
        robot.tap(containing: robot.text("space.detail.memberCount %lld", 3))
        try audit(robot, "成员")
        robot.tap("space.invite.title")
        try audit(robot, "邀请成员")
        robot.tap("space.invite.create")
        try audit(robot, "邀请二维码")
        robot.back()
        robot.back()
        robot.tap("room.manage")
        try audit(robot, "管理房间")
        robot.tap("room.create")
        try audit(robot, "新建房间")
        robot.tap("common.close")
        robot.back()
        robot.tap("space.bind.title")
        try audit(robot, "绑定设备")
        robot.back()
        robot.tap("common.more")
        robot.tap("space.transfer.title")
        try audit(robot, "转让空间")
        robot.back()
        robot.back()
        robot.back()
    }

    private func me(_ robot: AppRobot) throws {
        robot.tap(containing: robot.text("tenant.switch"))
        try audit(robot, "我的企业")
        robot.tap("tenant.list.joinOther")
        try audit(robot, "选择企业")
        robot.back()
        robot.back()
        robot.tap("about.title")
        try audit(robot, "关于")
        robot.tap("about.licenses")
        try audit(robot, "开源许可")
        robot.tap(containing: "Ktor")
        try audit(robot, "许可全文")
    }

    private func audit(_ robot: AppRobot, _ page: String) throws {
        // 等页面切换和加载的动画停下来，过程中的画面不算
        Thread.sleep(forTimeInterval: 1.2)
        // 截图留在测试结果里，方便人工看一遍
        let screenshot = XCTAttachment(screenshot: robot.app.screenshot(), quality: .medium)
        screenshot.name = page
        screenshot.lifetime = .keepAlways
        add(screenshot)
        try robot.app.performAccessibilityAudit(for: .all.subtracting(.contrast)) { [self] issue in
            if !isExpected(issue) { problems.append("\(page)：\(issue.compactDescription)，“\(issue.element?.label ?? "")”，\(issue.element?.frame ?? .zero)") }
            return true
        }
    }

    private func isExpected(_ issue: XCUIAccessibilityAuditIssue) -> Bool {
        // 系统搜索框的占位文字不能换行，也不能缩小
        if issue.auditType == .textClipped, issue.element?.elementType == .searchField { return true }
        guard issue.auditType == .dynamicType else { return false }
        // 头像里的首字只作装饰，名称就在旁边。延迟加载的列表在审查调大字号时会移出屏幕，被当成部分支持
        return issue.element?.label.count == 1 || issue.compactDescription.contains("partially")
    }
}
