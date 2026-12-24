import DesignSystem
import Observation
@preconcurrency import Shared
import SwiftUI

/// 一个空间的详情和操作。空间里的各个页面都用它，空间特有的两种失败在这里统一处理
@MainActor
@Observable
final class SpaceModel {
    let id: String
    private(set) var detail: LoadState<SpaceDetail> = .loading
    /// 我自己，成员页面用来区分
    private(set) var userId: String?
    /// 空间不存在或者我已经不是成员，说明后要关掉这个空间的页面
    fileprivate(set) var gone: String?
    let submit = SubmitState()

    init(id: String) {
        self.id = id
    }

    var space: SpaceDetail? {
        if case let .loaded(space) = detail { space } else { nil }
    }

    /// - Parameter withUser: 还要知道我是哪个成员
    func load(_ client: ThingLinks, withUser: Bool = false) async {
        detail.restart()
        let state = await LoadState.result {
            if withUser, userId == nil { userId = try await client.users.me().id }
            return try await result(of: { try await client.spaces.detail(id: id) })
        }
        if let state { detail = state }
    }

    /// 查询空间里的其他内容，空间不存在时也要说明
    func result<Value>(of fetch: @MainActor () async throws -> Value) async throws -> Value {
        do {
            return try await fetch()
        } catch {
            if let error = error.apiException { report(error) }
            throw error
        }
    }

    /// 查询失败的原因是空间不存在时，要说明并关掉页面
    func report(_ error: ApiException) {
        if error.spaceError == .gone { gone = error.message }
    }

    /// 改动空间里的内容，成功时返回 true
    @discardableResult
    func perform(_ client: ThingLinks, _ work: @MainActor () async throws -> Void) async -> Bool {
        var failure: SpaceError?
        let done = await submit.run {
            do { try await work() } catch {
                failure = error.apiException?.spaceError
                // 空间已经不在时换成 gone 的提示
                if failure == .gone { gone = error.displayMessage } else { throw error }
            }
        }
        // 角色刚被调整过，刷新后按新的角色显示操作
        if failure == .role { await load(client) }
        return done && failure == nil
    }

    /// 空间角色不够时只说明原因
    func deny(_ reason: String) {
        submit.message = reason
    }
}

extension View {
    /// 弹出空间操作的提示。空间不存在时，确认后关掉这个空间的页面
    func spaceAlerts(_ model: SpaceModel) -> some View { modifier(SpaceAlerts(model: model)) }
}

private struct SpaceAlerts: ViewModifier {
    @Bindable var model: SpaceModel
    @Environment(Navigator.self) private var navigator

    func body(content: Content) -> some View {
        content
            .dialog(message: Bindable(model.submit).message)
            .dialog(message: $model.gone, confirm: { navigator.leaveSpace() })
    }
}
