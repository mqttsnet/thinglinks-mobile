import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 用字典里的名称和颜色显示一个值。还没有取到、取不到或者字典里没有时显示原值
struct DictTag: View {
    let type: String
    let value: String
    @Environment(DictStore.self) private var dicts

    var body: some View {
        TLTag(item?.text ?? value, tone: item?.tag ?? .neutral)
            .task(id: type) { await dicts.load(type) }
    }

    private var item: DictItem? {
        guard case let .loaded(items) = dicts.state(type) else { return nil }
        return items.first { $0.key == value }
    }
}

#if DEBUG
private struct Samples: View {
    var body: some View {
        TLCard {
            TLListRow("一般", trailing: { DictTag(type: "level", value: "2") })
            TLListRow("严重", trailing: { DictTag(type: "level", value: "3") })
            TLListRow("已经停用", trailing: { DictTag(type: "level", value: "0") })
            TLListRow("字典里没有", trailing: { DictTag(type: "level", value: "9") })
            TLListRow("取不到字典", trailing: { DictTag(type: "none", value: "3") })
        }
        .environment(DictStore.preview)
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
#endif
