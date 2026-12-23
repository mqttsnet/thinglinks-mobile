import SwiftUI

public struct TLListRow<Leading: View, Trailing: View>: View {
    private let title: String
    private let detail: String?
    private let press: (() -> Void)?
    private let leading: Leading
    private let trailing: Trailing

    /// - Parameter press: 传入后整行可以点击，并显示箭头
    public init(
        _ title: String,
        detail: String? = nil,
        press: (() -> Void)? = nil,
        @ViewBuilder leading: () -> Leading = { EmptyView() },
        @ViewBuilder trailing: () -> Trailing = { EmptyView() }
    ) {
        self.title = title
        self.detail = detail
        self.press = press
        self.leading = leading()
        self.trailing = trailing()
    }

    public var body: some View {
        if let press {
            Button(action: press) { row }.buttonStyle(.plain)
        } else {
            row
        }
    }

    private var row: some View {
        HStack(spacing: TLSize.space3) {
            leading
            VStack(alignment: .leading, spacing: 2) {
                Text(title).foregroundStyle(Color.textPrimary)
                if let detail { Text(detail).font(.footnote).foregroundStyle(Color.textSecondary) }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            trailing
            if press != nil {
                TLIcon.chevronRight.image
                    .resizable()
                    .frame(width: 16, height: 16)
                    .foregroundStyle(Color.textTertiary)
                    .accessibilityHidden(true)
            }
        }
        .padding(.horizontal, TLSize.space4)
        .padding(.vertical, TLSize.space3)
        .frame(minHeight: 52)
        .contentShape(.rect)
    }
}

#Preview {
    TLCard {
        TLListRow("客厅", detail: "3 台设备", press: {})
        TLListRow("版本", trailing: { Text("1.0") })
    }
    .padding()
    .background(Color.surfacePage)
}
