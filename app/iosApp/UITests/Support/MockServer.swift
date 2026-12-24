import Foundation
import Network

/// 界面测试用的模拟服务，跑在测试进程里，只监听本机，不会连到真实服务
final class MockServer: Sendable {
    struct Request {
        let method: String
        /// 不含网关前缀，例如 `/mobile/space`
        let path: String
        let query: [String: String]
        let body: [String: any Sendable]
    }

    private let listener: NWListener
    private let queue = DispatchQueue(label: "mock-server")

    /// - Parameter handle: 返回响应体里的 `data`，或者抛出 `MockError`
    init(handle: @escaping @Sendable (Request) throws -> Any) throws {
        let parameters = NWParameters.tcp
        parameters.requiredLocalEndpoint = .hostPort(host: .ipv4(.loopback), port: .any)
        listener = try NWListener(using: parameters)
        let ready = DispatchSemaphore(value: 0)
        listener.stateUpdateHandler = { if case .ready = $0 { ready.signal() } }
        listener.newConnectionHandler = { [queue] connection in
            connection.start(queue: queue)
            Self.receive(connection, Data(), handle)
        }
        listener.start(queue: queue)
        guard ready.wait(timeout: .now() + 5) == .success else { throw URLError(.cannotConnectToHost) }
    }

    deinit { listener.cancel() }

    var baseURL: String { "http://127.0.0.1:\(listener.port?.rawValue ?? 0)/api" }

    private static func receive(_ connection: NWConnection, _ received: Data, _ handle: @escaping @Sendable (Request) throws -> Any) {
        connection.receive(minimumIncompleteLength: 1, maximumLength: 1 << 16) { data, _, finished, _ in
            let received = received + (data ?? Data())
            if let request = parse(received) {
                // 一个请求一个连接，不用处理连接复用
                connection.send(content: response(to: request, handle), completion: .contentProcessed { _ in connection.cancel() })
            } else if finished {
                connection.cancel()
            } else {
                receive(connection, received, handle)
            }
        }
    }

    /// 还没有收完时返回 nil
    private static func parse(_ data: Data) -> Request? {
        guard let end = data.firstRange(of: Data("\r\n\r\n".utf8)) else { return nil }
        let lines = String(decoding: data[..<end.lowerBound], as: UTF8.self).components(separatedBy: "\r\n")
        let length = lines.first { $0.lowercased().hasPrefix("content-length:") }.flatMap { Int($0.split(separator: ":")[1].trimmingCharacters(in: .whitespaces)) } ?? 0
        let body = data[end.upperBound...]
        let start = lines[0].split(separator: " ")
        guard body.count >= length, start.count == 3, let url = URLComponents(string: String(start[1])) else { return nil }
        return Request(
            method: String(start[0]),
            path: url.path.replacingOccurrences(of: "/api", with: "", options: .anchored),
            query: Dictionary((url.queryItems ?? []).map { ($0.name, $0.value ?? "") }) { $1 },
            body: (try? JSONSerialization.jsonObject(with: body)) as? [String: any Sendable] ?? [:]
        )
    }

    private static func response(to request: Request, _ handle: (Request) throws -> Any) -> Data {
        var reply: [String: Any] = ["code": 0, "msg": "ok"]
        do {
            reply["data"] = try handle(request)
        } catch {
            reply = ["code": 400, "msg": (error as? MockError)?.message ?? "\(error)", "data": NSNull()]
        }
        let body = (try? JSONSerialization.data(withJSONObject: reply)) ?? Data()
        return Data("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: \(body.count)\r\nConnection: close\r\n\r\n".utf8) + body
    }
}

struct MockError: Error {
    let message: String
}
