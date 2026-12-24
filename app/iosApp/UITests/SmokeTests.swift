import XCTest

/// 最主要的一条路：启动 → 同意 → 登录 → 选择企业 → 首页
@MainActor
final class SmokeTests: XCTestCase {
    override func setUp() async throws { continueAfterFailure = false }

    func testFirstLaunchToHome() throws {
        let robot = try AppRobot()
        robot.launch()
        robot.enterHome()
        XCTAssertTrue(robot.app.tabBars.buttons[robot.text("tab.home")].isSelected)

        // 重新打开后还是登录状态
        robot.launch(fresh: false)
        XCTAssertTrue(robot.app.tabBars.buttons[robot.text("tab.home")].waitForExistence(timeout: 10))
    }

    func testSwitchLanguage() throws {
        let robot = try AppRobot()
        robot.launch()
        robot.enterHome()
        robot.openTab("tab.me")
        robot.tap(containing: robot.text("me.language"))
        robot.tap(containing: "English")

        robot.language = .english
        XCTAssertTrue(robot.app.navigationBars[robot.text("tab.me")].waitForExistence(timeout: 5), "应当留在“我的”")
        XCTAssertTrue(robot.app.tabBars.buttons[robot.text("tab.home")].exists)

        // 启动参数里的系统语言仍然是中文，选过的要优先
        robot.language = .chinese
        robot.launch(fresh: false)
        robot.language = .english
        XCTAssertTrue(robot.app.tabBars.buttons[robot.text("tab.home")].waitForExistence(timeout: 10))

        // 选过英文后清掉数据，整页都跟随系统，不能一半中文一半英文
        robot.launch(followsSystem: true)
        robot.language = .chinese
        if !robot.app.staticTexts[robot.text("privacy.title")].waitForExistence(timeout: 10) { robot.language = .english }
        XCTAssertTrue(robot.app.staticTexts[robot.text("privacy.title")].exists)
        XCTAssertTrue(robot.app.buttons[robot.text("privacy.agree")].exists)
    }
}
