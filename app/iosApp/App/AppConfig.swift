import Foundation
@preconcurrency import Shared

/// 打包时写进 Info.plist 的配置，来自 Config 目录，运行中不能改
struct AppConfig {
    let client: ClientConfig
    let version: String
    /// 用户协议和隐私政策的地址，没有配置时为 nil
    let terms: URL?
    let policy: URL?
    let policyVersion: String
    /// 更新时打开的应用商店页面
    let store: URL

    var environment: AppEnvironment { client.environment }

    static func fromBundle(_ bundle: Bundle = .main) -> AppConfig {
        func value(_ key: String) -> String {
            #if DEBUG
            // 界面测试用启动参数换成自己的模拟服务，例如 -TLBaseURL http://127.0.0.1:端口/api
            if let argument = UserDefaults.standard.string(forKey: key) { return argument }
            #endif
            return bundle.object(forInfoDictionaryKey: key) as? String ?? ""
        }
        return AppConfig(
            client: ClientConfig(
                baseUrl: value("TLBaseURL"),
                clientId: value("TLClientID"),
                clientSecret: value("TLClientSecret"),
                localization: AppLocalization(),
                environment: AppEnvironment.companion.of(code: value("TLEnvironment"))
            ),
            version: value("CFBundleShortVersionString"),
            terms: URL(string: value("TLTermsURL")),
            policy: URL(string: value("TLPrivacyURL")),
            policyVersion: value("TLPolicyVersion"),
            store: store(id: value("TLAppStoreID"))
        )
    }

    /// 上架前还没有编号，只能打开应用商店首页
    private static func store(id: String) -> URL {
        let home = URL(string: "itms-apps://apps.apple.com")!
        return id.isEmpty ? home : home.appending(path: "app/id\(id)")
    }
}
