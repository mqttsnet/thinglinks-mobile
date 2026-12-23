import Foundation
import Observation
@preconcurrency import Shared

/// 应用级状态，持有共享逻辑的唯一实例
@MainActor
@Observable
final class AppModel {
    let client: ThingLinks
    private(set) var session: Session?
    private(set) var accessState: any AccessState

    /// 当前企业里的权限，还没有取得时为 nil
    var access: Access? { (accessState as? AccessStateReady)?.access }

    init(client: ThingLinks = ThingLinks(config: .fromBundle(), store: KeychainSessionStore())) {
        self.client = client
        session = client.session.value
        accessState = client.access.state.value
    }

    func observeSession() async {
        for await session in client.session { self.session = session }
    }

    func observeAccess() async {
        for await state in client.access.state { accessState = state }
    }

    /// 一直运行，切换企业和收到没有权限时由共享逻辑重新获取
    func keepAccessUpdated() async {
        try? await client.access.keepUpdated()
    }

    /// 已有结果时失败了界面不会变，返回原因由页面提示
    @discardableResult
    func loadAccess() async -> String? {
        let error = try? await client.access.load()
        return access == nil ? nil : error?.message
    }

    func signOut() async {
        try? await client.auth.signOut()
    }
}

private extension ClientConfig {
    static func fromBundle(_ bundle: Bundle = .main) -> ClientConfig {
        func value(_ key: String) -> String { bundle.object(forInfoDictionaryKey: key) as? String ?? "" }
        return ClientConfig(baseUrl: value("TLBaseURL"), clientId: value("TLClientID"), clientSecret: value("TLClientSecret"))
    }
}
