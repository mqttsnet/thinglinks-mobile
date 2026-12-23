import Foundation
@preconcurrency import Shared

/// 同意过的协议版本，只存在本机。和登录态分开存，退出登录不清除
final class DefaultsConsentStore: PrivacyConsentStore {
    private let key = "privacy.consentedVersion"

    func load() -> String? { UserDefaults.standard.string(forKey: key) }

    func save(version: String) { UserDefaults.standard.set(version, forKey: key) }
}
