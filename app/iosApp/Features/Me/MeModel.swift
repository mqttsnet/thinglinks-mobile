import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class MeModel {
    struct Profile {
        let user: User
        let tenant: Tenant?

        /// 中间四位打码，例如 138****0000
        var mobile: String? {
            guard let mobile = user.mobile, mobile.count == 11 else { return user.mobile }
            return "\(mobile.prefix(3))****\(mobile.suffix(4))"
        }
    }

    private(set) var profile: LoadState<Profile> = .loading

    func load(_ client: ThingLinks, tenantId: String?) async {
        profile.restart()
        let state = await LoadState.result {
            let user = try await client.users.me()
            let tenants = try await client.tenants.mine()
            return Profile(user: user, tenant: tenants.first { $0.id == tenantId })
        }
        if let state { profile = state }
    }
}
