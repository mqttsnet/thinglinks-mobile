import DesignSystem
import Foundation
@preconcurrency import Shared
import Testing

@testable import ThingLinks

@Suite("界面语言", .serialized)
@MainActor
struct LanguageTests {
    @Test("每种语言都有文案，也在 Info.plist 里声明了")
    func complete() {
        let folders = AppLanguage.allCases.map(\.folder)
        #expect(folders.filter { Bundle.main.path(forResource: $0, ofType: "lproj") == nil } == [])
        #expect(Bundle.main.object(forInfoDictionaryKey: "CFBundleLocalizations") as? [String] == folders)
    }

    @Test("选过以后马上生效，下次启动还在；跟随系统时清掉")
    func choose() {
        let model = LanguageModel()
        let before = model.chosen
        defer { model.choose(before) }

        model.choose(.english)
        #expect(String(localized: "tab.home") == "Home")
        #expect(AppLocalization().language == .english)
        #expect(LanguageModel().chosen == .english)

        model.choose(.chinese)
        #expect(String(localized: "tab.home") == "首页")
        #expect(LanguageModel().chosen == .chinese)

        model.choose(nil)
        #expect(LanguageModel().chosen == nil)
    }

    @Test("地区跟着用户，不跟着语言")
    func region() {
        let model = LanguageModel()
        let before = model.chosen
        defer { model.choose(before) }
        model.choose(.english)
        #expect(model.locale.language.languageCode?.identifier == "en")
        #expect(model.locale.region == Locale.autoupdatingCurrent.region)
    }

    @Test("每种错误都有说明")
    func errors() {
        for kind in ApiErrorKind.allCases { #expect(!AppLocalization().message(kind: kind).hasPrefix("error.")) }
    }
}
