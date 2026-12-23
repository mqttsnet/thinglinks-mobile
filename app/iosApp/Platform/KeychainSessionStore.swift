import Foundation
import Security
@preconcurrency import Shared

/// 登录态存在钥匙串里，只在本机解锁后可读，不随备份迁移到其他设备
final class KeychainSessionStore: SessionStore {
    private struct Stored: Codable {
        let token: String
        let refreshToken: String
        let tenantId: String?
    }

    private let query: [CFString: Any] = [
        kSecClass: kSecClassGenericPassword,
        kSecAttrService: "com.mqttsnet.thinglinks.session",
        kSecAttrAccount: "current",
    ]

    func load() -> Session? {
        var result: CFTypeRef?
        let read = query.merging([kSecReturnData: true, kSecMatchLimit: kSecMatchLimitOne]) { $1 }
        guard SecItemCopyMatching(read as CFDictionary, &result) == errSecSuccess,
              let data = result as? Data,
              let stored = try? JSONDecoder().decode(Stored.self, from: data)
        else { return nil }
        return Session(token: stored.token, refreshToken: stored.refreshToken, tenantId: stored.tenantId)
    }

    func save(session: Session?) {
        SecItemDelete(query as CFDictionary)
        guard let session,
              let data = try? JSONEncoder().encode(Stored(token: session.token, refreshToken: session.refreshToken, tenantId: session.tenantId))
        else { return }
        let item = query.merging([kSecValueData: data, kSecAttrAccessible: kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly]) { $1 }
        SecItemAdd(item as CFDictionary, nil)
    }
}
