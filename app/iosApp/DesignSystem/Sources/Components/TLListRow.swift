import SwiftUI

public struct TLListRow<Leading: View, Trailing: View>: View {
    private let title: String
    private let detail: String?
    private let press: (() -> Void)?
    private let leading: Leading
    private let trailing: Trailing
    @Environment(\.dynamicTypeSize) private var typeSize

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

    /// 辅助功能的大字号把后置内容放到下面，否则标题会被挤成一列
    private var content: AnyLayout {
        typeSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: TLSize.space1))
            : AnyLayout(HStackLayout(spacing: TLSize.space3))
    }

    private var row: some View {
        HStack(spacing: TLSize.space3) {
            leading
            content {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).foregroundStyle(.labelPrimary)
                    if let detail { Text(detail).font(.footnote).foregroundStyle(.labelSecondary) }
                }
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
                trailing
            }
            if press != nil {
                TLIcon.chevronRight.image
                    .resizable()
                    .frame(width: 16, height: 16)
                    .foregroundStyle(.labelTertiary)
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
