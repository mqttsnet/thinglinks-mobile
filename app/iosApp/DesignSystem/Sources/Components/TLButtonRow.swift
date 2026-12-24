import SwiftUI

extension EnvironmentValues {
    @Entry var buttonFillsHeight = false
}

/// 并排的按钮。文字长短不同、有的换行时也一样高；辅助功能的大字号改成竖排
public struct TLButtonRow<Content: View>: View {
    private let content: Content
    @Environment(\.dynamicTypeSize) private var typeSize

    public init(@ViewBuilder content: () -> Content) {
        self.content = content()
    }

    public var body: some View {
        if typeSize.isAccessibilitySize {
            VStack(spacing: TLSize.space3) { content }
        } else {
            HStack(spacing: TLSize.space3) { content }
                .environment(\.buttonFillsHeight, true)
                .fixedSize(horizontal: false, vertical: true)
        }
    }
}

private struct Samples: View {
    var body: some View {
        TLButtonRow {
            TLButton("Copy invitation code", variant: .secondary, fullWidth: true) {}
            TLButton("Revoke", variant: .danger, fullWidth: true) {}
        }
        .padding()
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
