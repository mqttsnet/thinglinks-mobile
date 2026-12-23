import DesignSystem
import Foundation
@preconcurrency import Shared

extension Error {
    /// Kotlin 抛出的异常放在 NSError 的 userInfo 里
    var apiException: ApiException? { (self as NSError).userInfo["KotlinException"] as? ApiException }

    /// 可以直接展示给用户的提示
    var displayMessage: String { apiException?.message ?? localizedDescription }
}

extension ApiException {
    var stateKind: TLStateView.Kind {
        switch kind {
        case .offline: .offline
        case .signedOut: .signedOut
        case .forbidden: .forbidden
        case .unavailable, .business: .error
        }
    }
}
