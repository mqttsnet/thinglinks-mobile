import SwiftUI

/// 几个选项里选一个，最多 4 项，再多用列表。一行放不下时改成竖排
public struct TLSegmented<Value: Hashable>: View {
    private let label: String
    private let options: [(value: Value, text: String)]
    @Binding private var selection: Value
    @Environment(\.dynamicTypeSize) private var typeSize
    @Environment(\.isEnabled) private var isEnabled

    /// - Parameter label: 只给读屏用
    public init(_ label: String, options: [(value: Value, text: String)], selection: Binding<Value>) {
        self.label = label
        self.options = options
        _selection = selection
    }

    public var body: some View {
        content
            .accessibilityElement(children: .contain)
            .accessibilityLabel(label)
    }

    @ViewBuilder
    private var content: some View {
        // 系统分段控件的文字不随字号变大，所以辅助功能的大字号一律竖排
        if typeSize.isAccessibilitySize {
            column
        } else {
            ViewThatFits(in: .horizontal) {
                row
                column
            }
        }
    }

    private var row: some View {
        Picker(label, selection: $selection) {
            ForEach(options, id: \.value) { Text($0.text).tag($0.value) }
        }
        .pickerStyle(.segmented)
    }

    private var column: some View {
        VStack(spacing: 0) {
            ForEach(options, id: \.value) { option in
                let selected = option.value == selection
                Button { selection = option.value } label: {
                    HStack(spacing: TLSize.space2) {
                        Text(option.text).frame(maxWidth: .infinity, alignment: .leading).multilineTextAlignment(.leading)
                        TLIcon.check.image.opacity(selected ? 1 : 0).accessibilityHidden(true)
                    }
                    .fontWeight(selected ? .semibold : .regular)
                    .foregroundStyle(selected ? Color.brand : .textPrimary)
                    .padding(.horizontal, TLSize.space4)
                    .padding(.vertical, TLSize.space2)
                    .frame(minHeight: 44)
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(selected ? .isSelected : [])
            }
        }
        .background(Color.surfaceInset, in: .rect(cornerRadius: TLSize.radiusM, style: .continuous))
        .opacity(isEnabled ? 1 : 0.4)
    }
}

private struct Samples: View {
    @State private var minutes = 30
    @State private var mode = 0

    var body: some View {
        VStack(spacing: TLSize.space4) {
            TLSegmented("有效期", options: [(30, "30 分钟"), (120, "2 小时"), (1440, "24 小时")], selection: $minutes)
            TLSegmented("放不下时竖排", options: [(0, "按设定的时间自动开关"), (1, "跟随光照强度调节"), (2, "手动控制")], selection: $mode)
            TLSegmented("不可用", options: [(30, "成员"), (120, "管理员")], selection: $minutes).disabled(true)
        }
        .padding()
        .background(Color.surfaceCard)
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { ScrollView { Samples() }.dynamicTypeSize(.accessibility5) }
