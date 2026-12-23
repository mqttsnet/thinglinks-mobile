import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class JoinTenantModel {
    private(set) var tenants: LoadState<[JoinableTenant]> = .loading
    private(set) var joining: String?
    let submit = SubmitState()

    func load(_ client: ThingLinks, keyword: String) async {
        tenants.restart()
        if let state = await LoadState.result(of: { try await client.tenants.joinable(keyword: keyword) }) { tenants = state }
    }

    /// 成功后登录态里换成这家企业，根页面自动切换
    func join(_ client: ThingLinks, id: String) async {
        joining = id
        await submit.run { try await client.tenants.join(id: id) }
        joining = nil
    }
}
