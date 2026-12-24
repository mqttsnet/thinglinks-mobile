import Observation
@preconcurrency import Shared

/// 下发命令以后的进展
enum CommandState {
    case waiting, success, failed
    /// 设备没有回应，不代表没有执行
    case timeout
}

/// 一个面板里正在执行的命令。同一条命令没有结果之前不能重复下发
@MainActor
@Observable
final class PanelCommands {
    private(set) var states: [String: CommandState] = [:]
    /// 每次下发加一，超时以后才到的结果就不会算到下一次头上
    private var runs: [String: Int] = [:]

    func run(_ command: String, timeout: Duration, _ work: @escaping @MainActor () async throws -> Void) {
        guard states[command] != .waiting else { return }
        let run = (runs[command] ?? 0) + 1
        runs[command] = run
        states[command] = .waiting
        let sending = Task {
            do {
                try await work()
                finish(command, run: run, .success)
            } catch {
                // 超时后会取消，这时已经有结果了
                if !Task.isCancelled { Log.shared.warn(tag: "panel", message: "执行失败：\(command) \(error.displayMessage)", error: nil) }
                finish(command, run: run, .failed)
            }
        }
        Task {
            try? await Task.sleep(for: timeout)
            finish(command, run: run, .timeout)
            sending.cancel()
        }
    }

    /// 设备上报了新的值，之前的失败和超时不用再提示
    func reported(_ commands: some Sequence<String>) {
        for command in commands where states[command] != .waiting { states[command] = nil }
    }

    /// 先到的算数
    private func finish(_ command: String, run: Int, _ state: CommandState) {
        guard runs[command] == run, states[command] == .waiting else { return }
        states[command] = state
    }
}
