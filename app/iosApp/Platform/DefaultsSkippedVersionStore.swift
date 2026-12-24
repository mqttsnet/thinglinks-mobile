import Foundation
@preconcurrency import Shared

/// 用户跳过的版本，只存在本机
final class DefaultsSkippedVersionStore: SkippedVersionStore {
    private let key = "update.skippedVersion"

    func load() -> String? { UserDefaults.standard.string(forKey: key) }

    func save(version: String) { UserDefaults.standard.set(version, forKey: key) }
}
