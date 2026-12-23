import Foundation
import Observation

/// 首页显示哪个空间。每家企业各记一个，存在本机
@MainActor
@Observable
final class HomeSpace {
    /// 首页正在显示的空间，还没有取得空间列表时是上次选的
    private(set) var id: String?
    private let key: String

    init(tenant: String) {
        key = "homeSpace.\(tenant)"
        id = UserDefaults.standard.string(forKey: key)
    }

    func show(_ id: String) {
        self.id = id
        UserDefaults.standard.set(id, forKey: key)
    }

    /// 取得空间列表后调用，返回应当显示的空间。选过的空间暂时不在列表里时不清掉记录
    func resolve(in spaces: [String]) -> String? {
        let chosen = Self.choose(saved: UserDefaults.standard.string(forKey: key), from: spaces)
        if id != chosen { id = chosen }
        return chosen
    }

    /// 上次选的还在就用它，否则用第一个
    nonisolated static func choose(saved: String?, from spaces: [String]) -> String? {
        spaces.first { $0 == saved } ?? spaces.first
    }
}
