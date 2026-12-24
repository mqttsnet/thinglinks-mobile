import SwiftUI

/// 只有图标的按钮，点击区域不小于 44。放进导航栏时外观由系统决定
public struct TLIconButton: View {
    private let icon: TLIcon
    private let label: String
    private let press: () -> Void

    /// - Parameter label: 只给读屏用
    public init(_ icon: TLIcon, label: String, press: @escaping () -> Void) {
        self.icon = icon
        self.label = label
        self.press = press
    }

    public var body: some View {
        Button(action: press) {
            Label { Text(label) } icon: { icon.image }
                .labelStyle(.iconOnly)
                .frame(minWidth: 44, minHeight: 44)
                .contentShape(.rect)
        }
        // 图标不随字号变大，长按时由系统放大显示名称
        .accessibilityShowsLargeContentViewer()
    }
}

private struct Samples: View {
    var body: some View {
        HStack {
            TLIconButton(.scan, label: "扫一扫") {}
            TLIconButton(.trash, label: "删除") {}.disabled(true)
        }
        .padding()
        .background(Color.surfacePage)
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
