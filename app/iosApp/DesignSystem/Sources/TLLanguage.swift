import Foundation
import os

/// 界面正在用的语言。系统的 `Bundle` 要重新启动才会换语言，应用内切换要马上生效，所以自己按语言找文案。
/// `Text("键")` 跟着环境里的 `locale` 走，不用它
public enum TLLanguage {
    private static let current = OSAllocatedUnfairLock(initialState: "zh-Hans")

    /// 文案目录的名称，例如 `zh-Hans`、`en`。请求在后台线程也会读它
    public static var code: String {
        get { current.withLock { $0 } }
        set { current.withLock { $0 = newValue } }
    }

    /// 当前语言的文案。没有这种语言时用原来的
    public static func strings(in bundle: Bundle) -> Bundle {
        bundle.path(forResource: code, ofType: "lproj").flatMap(Bundle.init(path:)) ?? bundle
    }
}

extension Bundle {
    /// 组件自带的文案
    static var strings: Bundle { TLLanguage.strings(in: .module) }
}
