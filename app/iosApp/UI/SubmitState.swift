import Observation
import SwiftUI

/// 提交类操作的公用状态：进行中不能重复提交，失败时提示原因
@MainActor
@Observable
final class SubmitState {
    private(set) var running = false
    var message: String?

    /// 成功时返回 true
    @discardableResult
    func run(_ work: @MainActor () async throws -> Void) async -> Bool {
        guard !running else { return false }
        running = true
        defer { running = false }
        do {
            try await work()
            return true
        } catch is CancellationError {
            return false
        } catch {
            message = error.displayMessage
            return false
        }
    }
}

extension View {
    /// 有提示时弹出，确认后清空
    func messageAlert(_ message: Binding<String?>, onConfirm: @escaping () -> Void = {}) -> some View {
        let shown = Binding { message.wrappedValue != nil } set: { if !$0 { message.wrappedValue = nil } }
        return alert(message.wrappedValue ?? "", isPresented: shown) {
            Button("common.confirm", action: onConfirm)
        }
    }
}
