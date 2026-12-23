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

    var environment: AppEnvironment { client.environment }

    static func fromBundle(_ bundle: Bundle = .main) -> AppConfig {
        func value(_ key: String) -> String { bundle.object(forInfoDictionaryKey: key) as? String ?? "" }
        return AppConfig(
            client: ClientConfig(
                baseUrl: value("TLBaseURL"),
                clientId: value("TLClientID"),
                clientSecret: value("TLClientSecret"),
                environment: AppEnvironment.companion.of(code: value("TLEnvironment"))
            ),
            version: value("CFBundleShortVersionString"),
            terms: URL(string: value("TLTermsURL")),
            policy: URL(string: value("TLPrivacyURL")),
            policyVersion: value("TLPolicyVersion")
        )
    }
}
