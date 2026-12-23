import Foundation
import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class NoTenantModel {
    let submit = SubmitState()

    /// 管理员可能已经添加了我，有可用的企业就进入第一家
    func refresh(_ client: ThingLinks) async {
        await submit.run {
            if let tenant = try await client.tenants.mine().first(where: \.available) {
                try await client.tenants.enter(id: tenant.id)
            } else {
                submit.message = String(localized: "tenant.none.pending")
            }
        }
    }
}
