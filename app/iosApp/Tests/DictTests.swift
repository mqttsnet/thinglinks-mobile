import DesignSystem
import Foundation
@preconcurrency import Shared
import Testing

@testable import ThingLinks

@Suite("数据字典", .serialized)
@MainActor
struct DictTests {
    private final class Source {
        var calls = 0
        var fails = false
    }

    private let source = Source()
    private let store: DictStore

    init() {
        TLLanguage.code = "zh-Hans"
        let source = source
        store = DictStore { _ in
            source.calls += 1
            try await Task.sleep(for: .milliseconds(20))
            if source.fails { throw URLError(.notConnectedToInternet) }
            return [item("1", "提示"), item("0", "旧等级", enabled: false)]
        }
    }

    @Test("同时用到几次只取一次")
    func once() async {
        async let first: Void = store.load("level")
        async let second: Void = store.load("level")
        _ = await (first, second)
        #expect(source.calls == 1)
        #expect(items()?.map(\.key) == ["1", "0"])
    }

    @Test("取不到时可以重试，取到过的不再重试")
    func retry() async {
        source.fails = true
        await store.load("level")
        guard case .failed = store.state("level") else { return #expect(Bool(false), "应当失败") }
        source.fails = false
        await store.retry()
        #expect(items()?.count == 2)
        await store.retry()
        #expect(source.calls == 2)
    }

    @Test("选项只列启用的")
    func enabledOnly() {
        #expect(DictPicker.options(in: [item("1", "提示"), item("0", "旧等级", enabled: false)], selection: "1").map(\.text) == ["提示"])
    }

    @Test("正在用的已经停用或删除时也列出来，但不能选")
    func currentStays() {
        let items = [item("1", "提示"), item("0", "旧等级", enabled: false)]
        let retired = DictPicker.options(in: items, selection: "0")
        #expect(retired.map(\.text) == ["提示", "旧等级"])
        #expect(retired.map(\.enabled) == [true, false])
        let deleted = DictPicker.options(in: items, selection: "88")
        #expect(deleted.last?.text == "88")
        #expect(deleted.last?.enabled == false)
    }

    @Test("名称按界面语言取，切换后马上变")
    func language() {
        let item = DictItem(key: "3", name: "严重", translations: #"{"en-US":"Critical"}"#, cssClass: "tag red", state: true)
        #expect(item.text == "严重")
        #expect(item.tag == .danger)
        TLLanguage.code = "en"
        #expect(item.text == "Critical")
        TLLanguage.code = "zh-Hans"
    }

    private func items() -> [DictItem]? {
        if case .loaded(let items) = store.state("level") { items } else { nil }
    }
}

private func item(_ key: String, _ name: String, enabled: Bool = true) -> DictItem {
    DictItem(key: key, name: name, translations: nil, cssClass: nil, state: KotlinBoolean(bool: enabled))
}
