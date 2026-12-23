import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class HomeModel {
    private(set) var spaces: LoadState<[SpaceSummary]> = .loading
    /// 正在显示的空间，还没有空间时为 nil
    private(set) var spaceId: String?
    private(set) var detail: LoadState<SpaceDetail> = .loading
    private(set) var favorites: LoadState<[SpaceDevice]> = .loading
    /// 空间刚被删除或者我被移出，说明后重新取列表
    var gone: String?

    /// 标题。空间列表里还没有刚加入的空间时，用详情里的名称
    var title: String? {
        if case let .loaded(space) = detail { return space.spaceName }
        guard case let .loaded(spaces) = spaces else { return nil }
        return spaces.first { $0.id == spaceId }?.spaceName
    }

    /// - Parameter withFavorites: 有首页的权限才查常用设备
    func load(_ client: ThingLinks, home: HomeSpace, withFavorites: Bool) async {
        spaces.restart()
        guard let state = await LoadState.result(of: { try await client.spaces.mine() }) else { return }
        spaces = state
        guard case let .loaded(list) = state else { return }
        await show(client, space: home.resolve(in: list.map(\.id)), withFavorites: withFavorites)
    }

    /// 换空间时先清掉上一个空间的内容。概览和常用设备互不影响
    func show(_ client: ThingLinks, space: String?, withFavorites: Bool) async {
        if space != spaceId {
            spaceId = space
            detail = .loading
            favorites = .loading
        }
        guard let space else { return }
        async let overview: Void = loadDetail(client, space: space)
        async let common: Void = withFavorites ? loadFavorites(client) : ()
        _ = await (overview, common)
    }

    func loadFavorites(_ client: ThingLinks) async {
        guard let space = spaceId else { return }
        favorites.restart()
        let state = await LoadState.result(of: { try await client.spaces.favorites(id: space) })
        // 请求期间可能换了空间
        if let state, space == spaceId { favorites = state }
    }

    private func loadDetail(_ client: ThingLinks, space: String) async {
        detail.restart()
        let state = await LoadState.result { () async throws -> SpaceDetail in
            do { return try await client.spaces.detail(id: space) } catch {
                if error.apiException?.spaceError == .gone, space == spaceId { gone = error.displayMessage }
                throw error
            }
        }
        if let state, space == spaceId { detail = state }
    }
}
