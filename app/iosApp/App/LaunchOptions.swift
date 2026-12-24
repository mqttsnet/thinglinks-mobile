#if DEBUG
import Foundation

/// 测试用的启动参数，只在调试包里有
enum LaunchOptions {
    /// `-TLReset YES`：清掉登录态、同意记录和缓存，像刚装好一样
    static func resetIfNeeded() {
        guard UserDefaults.standard.bool(forKey: "TLReset"), let domain = Bundle.main.bundleIdentifier else { return }
        UserDefaults.standard.removePersistentDomain(forName: domain)
        KeychainSessionStore().save(session: nil)
        FileCacheStore().clear()
    }

    /// 单元测试把应用当作宿主，这时不显示界面，也就不发请求
    static var isUnitTesting: Bool { ProcessInfo.processInfo.environment["XCTestConfigurationFilePath"] != nil }
}
#endif
