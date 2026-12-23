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

    struct Totals {
        let spaces: Int
        let devices: Int
    }

    private(set) var profile: LoadState<Profile> = .loading
    private(set) var totals: LoadState<Totals> = .loading

    /// - Parameter withSpaces: 有空间的权限才查数量
    func load(_ client: ThingLinks, tenantId: String?, withSpaces: Bool) async {
        async let profile: Void = loadProfile(client, tenantId: tenantId)
        async let totals: Void = withSpaces ? loadTotals(client) : ()
        _ = await (profile, totals)
    }

    func loadTotals(_ client: ThingLinks) async {
        totals.restart()
        let state = await LoadState.result {
            let spaces = try await client.spaces.mine()
            return Totals(spaces: spaces.count, devices: spaces.reduce(0) { $0 + Int($1.deviceCount) })
        }
        if let state { totals = state }
    }

    private func loadProfile(_ client: ThingLinks, tenantId: String?) async {
        profile.restart()
        let state = await LoadState.result {
            let user = try await client.users.me()
            let tenants = try await client.tenants.mine()
            return Profile(user: user, tenant: tenants.first { $0.id == tenantId })
        }
        if let state { profile = state }
    }
}
