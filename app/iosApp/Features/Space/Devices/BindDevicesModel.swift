import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class BindDevicesModel {
    let space: SpaceModel
    private(set) var devices: LoadState<[BindableDevice]> = .loading
    /// 还有下一页时的加载状态，没有时为 nil
    private(set) var more: LoadState<Void>?
    private(set) var bound: Set<String> = []
    private(set) var binding: String?
    private var pager: Pager<BindableDevice>?
    private var loadingMore: Task<Void, Never>?

    init(space: String) {
        self.space = SpaceModel(id: space)
    }

    func load(_ client: ThingLinks, keyword: String) async {
        let pager = client.spaces.bindablePager(id: space.id, keyword: keyword)
        self.pager = pager
        loadingMore?.cancel()
        loadingMore = nil
        devices.restart()
        try? await skie(pager).refresh()
        if pager === self.pager { show(pager) }
    }

    /// 绑定会让服务端的列表往前移，和取下一页同时进行可能漏掉几台，所以两件事不同时做
    func loadMore() async {
        guard let pager, more != nil, binding == nil, loadingMore == nil else { return }
        more = .loading
        // 滚走时页面会取消，但取消后 Pager 会一直停在加载中，所以单独运行
        let task = Task { _ = try? await skie(pager).loadMore() }
        loadingMore = task
        await task.value
        // 搜索词变了，这次的结果不要了
        guard pager === self.pager else { return }
        loadingMore = nil
        show(pager)
    }

    func bind(_ client: ThingLinks, device: String) async {
        binding = device
        await loadingMore?.value
        if await space.perform(client, { try await client.spaces.bindDevice(id: space.id, device: device) }) {
            pager?.markGone(key: device)
            bound.insert(device)
        }
        binding = nil
    }

    private func show(_ pager: Pager<BindableDevice>) {
        let state = pager.state.value
        if let error = state.error ?? state.moreError { space.report(error) }
        if let items = state.items {
            devices = .loaded(items)
            more = state.moreError.map { .failed(kind: $0.stateKind, message: $0.message) } ?? (state.hasMore ? .loading : nil)
        } else if let error = state.error {
            devices = .failed(kind: error.stateKind, message: error.message)
        }
    }
}
