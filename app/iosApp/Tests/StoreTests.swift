import Foundation
@preconcurrency import Shared
import Testing

@testable import ThingLinks

@Suite("本机存储")
@MainActor
struct StoreTests {
    @Test("缓存按键分开存，写 nil 是删除")
    func cache() {
        let folder = URL.temporaryDirectory.appending(path: UUID().uuidString)
        let store = FileCacheStore(folder: folder)
        #expect(store.read(key: "a/b") == nil)
        store.write(key: "a/b", value: "一")
        store.write(key: "a", value: "二")
        #expect(store.read(key: "a/b") == "一")
        #expect(FileCacheStore(folder: folder).read(key: "a") == "二")
        store.write(key: "a", value: nil)
        #expect(store.read(key: "a") == nil)
        store.clear()
        #expect(store.read(key: "a/b") == nil)
        #expect(!FileManager.default.fileExists(atPath: folder.path()))
    }

    @Test("首页显示上次选的空间，它不在了就显示第一个")
    func homeSpace() {
        #expect(HomeSpace.choose(saved: "2", from: ["1", "2"]) == "2")
        #expect(HomeSpace.choose(saved: "9", from: ["1", "2"]) == "1")
        #expect(HomeSpace.choose(saved: nil, from: []) == nil)
    }

    @Test("开源许可读得出来，每个组件都有全文")
    func licenses() throws {
        let book = try #require(LicenseBook.load(from: .main))
        #expect(!book.components.isEmpty)
        for license in book.components {
            let paragraphs = book.paragraphs(of: license)
            #expect(!paragraphs.isEmpty, "\(license.name) 没有全文")
            #expect(paragraphs.allSatisfy { !$0.contains("\n") })
        }
    }

    @Test("拖动后的顺序")
    func reorder() {
        #expect(Reorder.index(from: 0, to: 3) == 2)
        #expect(Reorder.index(from: 2, to: 0) == 0)
        #expect(Reorder.moving(["a", "b", "c"], from: 0, to: 2) == ["b", "c", "a"])
    }
}
