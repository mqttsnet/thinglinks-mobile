import DesignSystem
import SwiftUI

/// 按加载状态显示内容，加载中和失败时统一用 TLStateView。可以放在滚动页面里，也可以直接放在 List 里
struct LoadStateView<Value, Content: View>: View {
    let state: LoadState<Value>
    let retry: () -> Void
    @ViewBuilder let content: (Value) -> Content

    init(_ state: LoadState<Value>, retry: @escaping () -> Void, @ViewBuilder content: @escaping (Value) -> Content) {
        self.state = state
        self.retry = retry
        self.content = content
    }

    var body: some View {
        switch state {
        case .loading:
            TLStateView(.loading).plainListRow()
        case let .failed(kind, message):
            TLStateView(kind, message: message, action: (String(localized: "common.retry"), retry)).plainListRow()
        case let .loaded(value):
            content(value)
        }
    }
}

extension View {
    /// 在 List 里不显示行背景和分隔线
    func plainListRow() -> some View {
        listRowBackground(Color.clear).listRowSeparator(.hidden)
    }
}

#Preview {
    LoadStateView(LoadState<String>.failed(kind: .offline, message: "请稍后重试"), retry: {}) { Text($0) }
}
