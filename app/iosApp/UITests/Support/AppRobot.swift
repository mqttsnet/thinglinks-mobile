import XCTest

/// 启动应用并按文案的键操作。文案改了不用改测试，两种语言走同一套步骤
@MainActor
final class AppRobot {
    enum Language: String {
        case chinese = "zh-Hans"
        case english = "en"
    }

    let app = XCUIApplication()
    private let server: MockServer
    /// 界面现在的语言，切换后要跟着改
    var language: Language

    init(language: Language = .chinese) throws {
        self.language = language
        let backend = MockBackend()
        server = try MockServer { try backend.handle($0) }
    }

    /// - Parameters:
    ///   - fresh: 像刚装好一样，没有登录，也没有同意过协议
    ///   - followsSystem: 用模拟器自己的语言，不指定
    func launch(fresh: Bool = true, followsSystem: Bool = false, arguments: [String] = []) {
        app.launchArguments = ["-TLBaseURL", server.baseURL, "-TLReset", fresh ? "YES" : "NO"] + (followsSystem ? [] : ["-AppleLanguages", "(\(language.rawValue))"]) + arguments
        app.launch()
    }

    /// 同意协议，填手机号，走到输入验证码
    func requestCode() {
        tap("privacy.agree")
        let mobile = app.textFields.firstMatch
        XCTAssertTrue(mobile.waitForExistence(timeout: 10))
        mobile.tap()
        mobile.typeText("13800000000")
        tap("auth.code.send")
        XCTAssertTrue(codeField.waitForExistence(timeout: 10))
    }

    /// 填满后自动提交
    func enterCode() { codeField.typeText(MockBackend.code) }

    private var codeField: XCUIElement { app.textFields[text("codeField.label %lld", 6)] }

    func joinTenant() {
        tap(containing: text("tenant.join.title"))
        tap(containing: MockBackend.tenant)
        tap("tenant.join.action")
    }

    /// 登录并进入首页
    func enterHome() {
        requestCode()
        enterCode()
        joinTenant()
        XCTAssertTrue(app.buttons.containing(label: "一号温室温湿度").waitForExistence(timeout: 10), "首页没有显示常用设备")
    }

    /// 按文案的键点按钮
    func tap(_ key: String) { tap(app.buttons[text(key)].firstMatch) }

    /// 整行可以点的，读屏名称由几段拼成
    func tap(containing label: String) { tap(app.buttons.containing(label: label)) }

    /// 大字号时按钮可能在屏幕外，或者被标签栏盖住，先滚动到看得见
    private func tap(_ button: XCUIElement) {
        XCTAssertTrue(button.waitForExistence(timeout: 10), "没有出现：\(button)")
        for _ in 1...12 where !isVisible(button) { app.swipeUp(velocity: .slow) }
        button.tap()
    }

    private func isVisible(_ element: XCUIElement) -> Bool {
        let tabBar = app.tabBars.firstMatch
        let bottom = tabBar.exists ? tabBar.frame.minY : app.frame.maxY
        return element.isHittable && element.frame.midY < bottom
    }

    func openTab(_ key: String) { app.tabBars.buttons[text(key)].tap() }

    func back() { app.navigationBars.buttons.firstMatch.tap() }

    func text(_ key: String, _ arguments: any CVarArg...) -> String {
        let bundle = Bundle(for: Self.self).path(forResource: language.rawValue, ofType: "lproj").flatMap(Bundle.init(path:))
        let format = bundle?.localizedString(forKey: key, value: nil, table: nil) ?? key
        XCTAssertNotEqual(format, key, "没有这条文案")
        return arguments.isEmpty ? format : String(format: format, arguments: arguments)
    }
}

extension XCUIElementQuery {
    func containing(label: String) -> XCUIElement { matching(NSPredicate(format: "label CONTAINS %@", label)).firstMatch }
}
