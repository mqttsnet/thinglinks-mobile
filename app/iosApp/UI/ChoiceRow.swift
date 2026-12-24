import DesignSystem
import SwiftUI

/// `ChoiceRow` 的一个选项
struct Choice<Value: Hashable> {
    let value: Value
    let text: String
    /// 不能选的也列出来，用来说明现在是什么
    var enabled = true
}

/// 点开再选的一行：左边是标题，右边是现在的值
struct ChoiceRow<Value: Hashable, Leading: View>: View {
    let title: String
    let options: [Choice<Value>]
    @Binding var selection: Value
    let leading: Leading

    init(_ title: String, options: [Choice<Value>], selection: Binding<Value>, @ViewBuilder leading: () -> Leading = { EmptyView() }) {
        self.title = title
        self.options = options
        _selection = selection
        self.leading = leading()
    }

    var body: some View {
        Menu {
            ForEach(options, id: \.value) { option in
                Toggle(option.text, isOn: Binding { option.value == selection } set: { _ in selection = option.value }).disabled(!option.enabled)
            }
        } label: {
            TLListRow(title, leading: { leading }, trailing: {
                HStack(spacing: TLSize.space1) {
                    Text(options.first { $0.value == selection }?.text ?? String(localized: "common.choose")).multilineTextAlignment(.leading)
                    TLIcon.chevronDown.image.resizable().frame(width: 16, height: 16).accessibilityHidden(true)
                }
                .foregroundStyle(.labelSecondary)
            })
        }
        .buttonStyle(.plain)
        .disabled(options.isEmpty)
    }
}

private struct Samples: View {
    @State private var way = 1
    @State private var retired = 3
    @State private var nothing = 0

    var body: some View {
        TLCard {
            ChoiceRow("处理方式", options: options, selection: $way) { IconBadge(.settings) }
            ChoiceRow("现在的值不能再选", options: options, selection: $retired)
            ChoiceRow("还没有选", options: options, selection: $nothing)
            ChoiceRow("没有选项", options: [], selection: $nothing)
        }
    }

    private var options: [Choice<Int>] {
        [.init(value: 1, text: "现场检查"), .init(value: 2, text: "更换电池"), .init(value: 3, text: "远程重启", enabled: false)]
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
