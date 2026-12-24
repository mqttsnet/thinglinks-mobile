import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 从字典里选一项，放在卡片里占一行。4 项以内直接列出来，更多时点开再选
struct DictPicker: View {
    let title: String
    let type: String
    @Binding var selection: String?
    @Environment(DictStore.self) private var dicts

    init(_ title: String, type: String, selection: Binding<String?>) {
        self.title = title
        self.type = type
        _selection = selection
    }

    var body: some View {
        content.task(id: type) { await dicts.load(type) }
    }

    @ViewBuilder
    private var content: some View {
        let state = dicts.state(type)
        if case let .loaded(items) = state {
            let options = Self.options(in: items, selection: selection)
            if (1...4).contains(options.count) {
                segmented(options)
            } else {
                ChoiceRow(title, options: options, selection: $selection)
            }
        } else {
            // 取不到时也要看得出是哪一项
            VStack(alignment: .leading, spacing: 0) {
                caption.padding([.horizontal, .top], TLSize.space4)
                LoadStateView(state, style: .section, retry: { Task { await dicts.load(type) } }) { _ in EmptyView() }
            }
        }
    }

    private var caption: some View {
        Text(title).font(.subheadline).foregroundStyle(.labelSecondary)
    }

    /// 只列启用的。正在用的已经停用或删除时也要列出来，否则看不出现在是什么；换成别的以后就选不回来了
    static func options(in items: [DictItem], selection: String?) -> [Choice<String?>] {
        var options = items.filter { $0.enabled || $0.key == selection }.map { Choice<String?>(value: $0.key, text: $0.text, enabled: $0.enabled) }
        if let selection, !options.contains(where: { $0.value == selection }) {
            options.append(Choice(value: selection, text: selection, enabled: false))
        }
        return options
    }

    private func segmented(_ options: [Choice<String?>]) -> some View {
        VStack(alignment: .leading, spacing: TLSize.space2) {
            caption.accessibilityHidden(true)
            TLSegmented(title, options: options.map { ($0.value, $0.text) }, selection: $selection)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, TLSize.space4)
        .padding(.vertical, TLSize.space3)
    }
}

#if DEBUG
private struct Samples: View {
    @State private var level: String? = "1"
    @State private var retired: String? = "0"
    @State private var way: String? = "2"
    @State private var nothing: String?

    var body: some View {
        ScrollView {
            TLCard {
                DictPicker("等级", type: "level", selection: $level)
                DictPicker("正在用的已经停用", type: "level", selection: $retired)
                DictPicker("处理方式", type: "many", selection: $way)
                DictPicker("还没有选", type: "many", selection: $nothing)
                DictPicker("取不到字典", type: "none", selection: $nothing)
            }
        }
        .environment(DictStore.preview)
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
#endif
