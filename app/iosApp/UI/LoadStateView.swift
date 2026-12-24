import DesignSystem
import SwiftUI

/// 按加载状态显示内容，加载中和失败时统一展示。可以放在滚动页面里，也可以直接放在 List 里
struct LoadStateView<Value, Content: View>: View {
    enum Style {
        /// 整页的内容，加载时是几张卡片，失败时用 TLStateView
        case page
        /// 页面里的一块，只占一行，不影响其他内容
        case section
    }

    let state: LoadState<Value>
    let style: Style
    let retry: () -> Void
    @ViewBuilder let content: (Value) -> Content

    init(_ state: LoadState<Value>, style: Style = .page, retry: @escaping () -> Void, @ViewBuilder content: @escaping (Value) -> Content) {
        self.state = state
        self.style = style
        self.retry = retry
        self.content = content
    }

    var body: some View {
        switch state {
        case .loading:
            switch style {
            case .page: TLSkeleton(.card).plainListRow()
            case .section: TLSkeleton(.text, rows: 2).padding(.horizontal, TLSize.space4).padding(.vertical, TLSize.space3)
            }
        case let .failed(kind, message):
            switch style {
            case .page: TLStateView(kind, message: message, action: (String(localized: "common.retry"), retry)).plainListRow()
            case .section: section(message)
            }
        case let .loaded(value):
            content(value)
        }
    }

    private func section(_ message: String) -> some View {
        AdaptiveStack(spacing: TLSize.space3) {
            Text(message)
                .font(.subheadline)
                .foregroundStyle(.labelSecondary)
                .frame(maxWidth: .infinity, alignment: .leading)
            Button("common.retry", action: retry).buttonStyle(.chip)
        }
        .padding(.horizontal, TLSize.space4)
        .frame(minHeight: 52)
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
    TLCard {
        LoadStateView(LoadState<String>.failed(kind: .offline, message: "请稍后重试"), style: .section, retry: {}) { Text($0) }
    }
}
