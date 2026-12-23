import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class TenantListModel {
    private(set) var tenants: LoadState<[Tenant]> = .loading
    /// 正在切换或设为默认的企业
    private(set) var busy: String?
    let submit = SubmitState()

    func load(_ client: ThingLinks) async {
        tenants.restart()
        if let state = await LoadState.result(of: { try await client.tenants.mine() }) { tenants = state }
    }

    /// 成功后根页面自动切换到新企业的首页
    func enter(_ client: ThingLinks, id: String) async {
        busy = id
        await submit.run { try await client.tenants.enter(id: id) }
        busy = nil
    }

    func setDefault(_ client: ThingLinks, id: String) async {
        busy = id
        if await submit.run({ try await client.tenants.setDefault(id: id) }) { await load(client) }
        busy = nil
    }
}
