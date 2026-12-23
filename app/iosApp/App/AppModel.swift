import Foundation
import Observation
@preconcurrency import Shared

/// 应用级状态，持有共享逻辑的唯一实例
@MainActor
@Observable
final class AppModel {
    let client: ThingLinks
    private(set) var session: Session?

    init(client: ThingLinks = ThingLinks(config: .fromBundle(), store: KeychainSessionStore())) {
        self.client = client
        session = client.session.value
    }

    func observeSession() async {
        for await session in client.session { self.session = session }
    }
}

private extension ClientConfig {
    static func fromBundle(_ bundle: Bundle = .main) -> ClientConfig {
        func value(_ key: String) -> String { bundle.object(forInfoDictionaryKey: key) as? String ?? "" }
        return ClientConfig(baseUrl: value("TLBaseURL"), clientId: value("TLClientID"), clientSecret: value("TLClientSecret"))
    }
}
