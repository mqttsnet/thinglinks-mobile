import DesignSystem

/// 页面数据的加载状态
enum LoadState<Value> {
    case loading
    case loaded(Value)
    case failed(kind: TLStateView.Kind, message: String)

    static func failure(_ error: any Error) -> LoadState {
        .failed(kind: error.apiException?.stateKind ?? .error, message: error.displayMessage)
    }

    /// 失败后重试时重新显示加载；已有数据时先保留，刷新完再替换
    mutating func restart() {
        if case .failed = self { self = .loading }
    }

    /// 被取消时返回 nil，调用方保留原来的状态
    @MainActor
    static func result(of fetch: @MainActor () async throws -> Value) async -> LoadState? {
        do {
            return .loaded(try await fetch())
        } catch is CancellationError {
            return nil
        } catch {
            return .failure(error)
        }
    }
}
