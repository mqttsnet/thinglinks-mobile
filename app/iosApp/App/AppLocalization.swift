import DesignSystem
import Foundation
@preconcurrency import Shared

/// 共享逻辑要用的语言和文字
final class AppLocalization: Localization {
    var language: AppLanguage { .current }

    func message(kind: ApiErrorKind) -> String {
        switch kind {
        case .offline: String(localized: "error.offline")
        case .unavailable: String(localized: "error.unavailable")
        case .signedOut: String(localized: "auth.expired")
        case .forbidden: String(localized: "error.forbidden")
        case .business: String(localized: "error.failed")
        }
    }
}

extension AppLanguage {
    /// 界面正在用的语言
    static var current: AppLanguage { AppLanguage.companion.resolve(chosen: nil, system: [TLLanguage.code]) }

    /// 文案目录的名称
    var folder: String {
        switch self {
        case .chinese: "zh-Hans"
        case .english: "en"
        }
    }

    /// 用这种语言自己的写法，看不懂当前语言的人也能找到
    var name: String {
        switch self {
        case .chinese: "简体中文"
        case .english: "English"
        }
    }
}

extension String {
    /// 取当前语言的文案。比系统的同名方法更具体，所以应用里写 `String(localized: "键")` 用的都是它，应用内切换语言后马上生效
    init(localized key: LocalizationValue) {
        self.init(localized: key, bundle: TLLanguage.strings(in: .main))
    }
}
