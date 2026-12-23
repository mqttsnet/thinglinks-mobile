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
    private var keyword = ""

    init(space: String) {
        self.space = SpaceModel(id: space)
    }

    func load(_ client: ThingLinks, keyword: String) async {
        self.keyword = keyword
        devices.restart()
        let state = await LoadState.result {
            try await space.result(of: { try await client.spaces.bindableDevices(id: space.id, keyword: keyword, page: 1) })
        }
        guard let state, keyword == self.keyword else { return }
        switch state {
        case .loading: break
        case let .failed(kind, message): devices = .failed(kind: kind, message: message)
        case let .loaded(page):
            devices = .loaded(page.devices)
            more = page.hasMore ? .loading : nil
        }
    }

    func loadMore(_ client: ThingLinks) async {
        guard more != nil, case let .loaded(loaded) = devices else { return }
        more = .loading
        let keyword = keyword
        let known = Set(loaded.map(\.deviceIdentification))
        let state = await LoadState.result {
            while true {
                let taken = taken
                let result = try await fetchMore(client, keyword: keyword, known: known, taken: taken.intersection(known).count)
                // 请求期间又绑定了设备，后面的往前移了，这次的结果可能漏掉几台
                if taken == self.taken { return result }
            }
        }
        guard let state, keyword == self.keyword else { return }
        switch state {
        case .loading: break
        case let .failed(kind, message): more = .failed(kind: kind, message: message)
        case let .loaded((fresh, hasMore)):
            devices = .loaded(loaded + fresh)
            more = hasMore ? .loading : nil
        }
    }

    func bind(_ client: ThingLinks, device: String) async {
        binding = device
        if await space.perform(client, { try await client.spaces.bindDevice(id: space.id, device: device) }) { bound.insert(device) }
        binding = nil
    }

    /// 已经绑定和正在绑定的，都可能不在服务端的列表里了
    private var taken: Set<String> { bound.union([binding].compactMap { $0 }) }

    private func fetchMore(_ client: ThingLinks, keyword: String, known: Set<String>, taken: Int) async throws -> (devices: [BindableDevice], hasMore: Bool) {
        var page = Self.nextPage(loaded: known.count, bound: taken)
        while true {
            let result = try await space.result(of: { try await client.spaces.bindableDevices(id: space.id, keyword: keyword, page: Int32(page)) })
            let fresh = result.devices.filter { !known.contains($0.deviceIdentification) }
            // 这一页可能都显示过了，继续往后找
            if !fresh.isEmpty || !result.hasMore { return (fresh, result.hasMore) }
            page += 1
        }
    }

    /// 绑定过的设备不再出现在服务端的列表里，后面的会往前移。按剩下的数量算下一页，否则会漏掉几台
    nonisolated static func nextPage(loaded: Int, bound: Int, size: Int = 20) -> Int { (loaded - bound) / size + 1 }
}
