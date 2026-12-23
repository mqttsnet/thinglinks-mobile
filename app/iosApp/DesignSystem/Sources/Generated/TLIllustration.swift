// 由 design/build.mjs 生成，不要手改
import SwiftUI

public enum TLIllustration: String, CaseIterable, Sendable {
    case bindMobile = "bind-mobile"
    case code = "code"
    case signIn = "sign-in"
    case spaceEmpty = "space-empty"
    case spaceReady = "space-ready"
    case spaceThumb = "space-thumb"
    case tenant = "tenant"

    /// 装饰图，读屏时跳过
    public var image: Image { Image(decorative: rawValue, bundle: .module) }
}
