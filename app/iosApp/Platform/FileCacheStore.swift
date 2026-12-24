import CryptoKit
import Foundation
@preconcurrency import Shared

/// 本地缓存，一个键一个文件。放在系统可以清理、不会备份的目录，读写失败当作没有缓存
final class FileCacheStore: CacheStore {
    private let folder: URL

    init(folder: URL = .cachesDirectory.appending(path: "responses")) {
        self.folder = folder
    }

    func read(key: String) -> String? {
        try? String(contentsOf: file(key), encoding: .utf8)
    }

    func write(key: String, value: String?) {
        guard let value else {
            try? FileManager.default.removeItem(at: file(key))
            return
        }
        try? FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
        try? Data(value.utf8).write(to: file(key), options: .atomic)
    }

    func clear() {
        try? FileManager.default.removeItem(at: folder)
    }

    /// 键里有斜杠，也可能很长，不能直接当文件名
    private func file(_ key: String) -> URL {
        folder.appending(path: SHA256.hash(data: Data(key.utf8)).map { String(format: "%02x", $0) }.joined())
    }
}
