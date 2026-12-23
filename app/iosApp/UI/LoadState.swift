import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 页面数据的加载状态
enum LoadState<Value> {
    case loading
    case loaded(Value)
    case failed(kind: TLStateView.Kind, message: String)

    static func failure(_ error: any Error) -> LoadState {
        // Kotlin 抛出的异常放在 NSError 的 userInfo 里
        guard let api = (error as NSError).userInfo["KotlinException"] as? ApiException else {
            return .failed(kind: .error, message: error.localizedDescription)
        }
        let kind: TLStateView.Kind = switch api.kind {
        case .offline: .offline
        case .signedOut: .signedOut
        case .forbidden: .forbidden
        case .unavailable, .business: .error
        }
        return .failed(kind: kind, message: api.message)
    }
}
