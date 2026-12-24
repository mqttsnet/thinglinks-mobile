import DesignSystem
import Foundation
import Observation
@preconcurrency import Shared

/// 界面语言。选过的记在系统设置的“应用语言”里，两处是同一个设置；退出登录不清除
@MainActor
@Observable
final class LanguageModel {
    private static let key = "AppleLanguages"

    /// 用户选过的，nil 表示跟随系统
    private(set) var chosen: AppLanguage?
    private(set) var current: AppLanguage

    /// 界面的语言加上用户所在的地区，日期和数字的写法仍然按地区
    var locale: Locale {
        var components = Locale.Components(locale: .autoupdatingCurrent)
        components.languageComponents = Locale.Language.Components(identifier: current.folder)
        return Locale(components: components)
    }

    init() {
        let domain = Bundle.main.bundleIdentifier.flatMap(UserDefaults.standard.persistentDomain(forName:))
        let saved = domain?[Self.key] as? [String] ?? []
        let chosen = saved.isEmpty ? nil : AppLanguage.companion.resolve(chosen: nil, system: saved)
        self.chosen = chosen
        current = chosen ?? Self.ofSystem
        TLLanguage.code = current.folder
    }

    func choose(_ language: AppLanguage?) {
        if let language {
            UserDefaults.standard.set([language.folder], forKey: Self.key)
        } else {
            UserDefaults.standard.removeObject(forKey: Self.key)
        }
        chosen = language
        current = language ?? Self.ofSystem
        TLLanguage.code = current.folder
    }

    /// 只看系统的，不算在这个应用里选过的
    private static var ofSystem: AppLanguage {
        let system = CFPreferencesCopyValue(key as CFString, kCFPreferencesAnyApplication, kCFPreferencesCurrentUser, kCFPreferencesAnyHost)
        return AppLanguage.companion.resolve(chosen: nil, system: system as? [String] ?? Locale.preferredLanguages)
    }
}
