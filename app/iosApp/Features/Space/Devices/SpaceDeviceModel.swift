import Foundation
import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class SpaceDeviceModel {
    let space: SpaceModel
    /// 首页常用设备的标识，按显示顺序
    private(set) var favorites: LoadState<[String]> = .loading
    private(set) var children: LoadState<[SpaceDevice]> = .loading
    private let id: String

    init(space: String, id: String) {
        self.space = SpaceModel(id: space)
        self.id = id
    }

    /// 设备已经不在空间里时为 nil
    var device: SpaceDevice? { space.space?.devices.first { $0.deviceIdentification == id } }

    /// - Parameters:
    ///   - withFavorites: 有首页的权限才查常用设备
    ///   - withChildren: 有设备的权限才查网关的子设备
    func load(_ client: ThingLinks, withFavorites: Bool, withChildren: Bool) async {
        await space.load(client)
        guard let device else { return }
        if withFavorites { await loadFavorites(client) }
        if device.isGateway, withChildren { await loadChildren(client) }
    }

    func loadFavorites(_ client: ThingLinks) async {
        favorites.restart()
        let state = await LoadState.result {
            try await space.result(of: { try await client.spaces.favorites(id: space.id) }).map(\.deviceIdentification)
        }
        if let state { favorites = state }
    }

    func loadChildren(_ client: ThingLinks) async {
        children.restart()
        let state = await LoadState.result {
            try await space.result(of: { try await client.spaces.childDevices(id: space.id, gateway: id) })
        }
        if let state { children = state }
    }

    /// 放到首页常用或者移出，成功时返回 true
    func toggleFavorite(_ client: ThingLinks) async -> Bool {
        guard case let .loaded(current) = favorites else { return false }
        let next = current.contains(id) ? current.filter { $0 != id } : current + [id]
        let limit = Int(SpaceRepository.companion.MAX_FAVORITES)
        guard next.count <= limit else {
            space.submit.message = String(localized: "favorite.edit.limit \(limit)")
            return false
        }
        let done = await space.perform(client) { try await client.spaces.saveFavorites(id: space.id, devices: next) }
        if done { favorites = .loaded(next) }
        return done
    }

    func unbind(_ client: ThingLinks) async -> Bool {
        await space.perform(client) { try await client.spaces.unbindDevice(id: space.id, device: id) }
    }
}
