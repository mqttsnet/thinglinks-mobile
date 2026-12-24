#if DEBUG
import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 面板的各种情况，只在预览里看
struct PanelPreview: View {
    enum Scene: String {
        case normal, missing, readOnly
    }

    /// 下发命令后的结果
    enum Reply: String {
        case success, failed, timeout
    }

    var scene = Scene.normal
    var reply = Reply.success
    @State private var values = Self.values

    var body: some View {
        ScrollView {
            PanelView(
                items: Panels.shared.parse(text: Self.panel, language: AppLanguage.current.code) ?? [],
                properties: scene == .missing ? Self.incomplete : Self.properties,
                values: scene == .missing ? ["valve.pressure": "NaN", "valve.power": "UNKNOWN"] : values,
                controllable: scene != .readOnly,
                timeout: .seconds(2)
            ) { command, params in
                try await Task.sleep(for: reply == .timeout ? .seconds(60) : .seconds(1))
                if reply == .failed { throw CancellationError() }
                values[command] = params.values.first
            }
            .padding(TLSize.space4)
        }
        .background(Color.surfacePage)
    }

    private static let panel = """
        {"schema":"tl-panel/1","items":[
          {"id":"flow","type":"read","size":"2x2","bind":{"value":"valve.flow"}},
          {"id":"pressure","type":"read","size":"1x1","bind":{"value":"valve.pressure"}},
          {"id":"power","type":"switch","size":"1x1","icon":"settings","title":{"zh-CN":"总开关","en-US":"Power"},"bind":{"value":"valve.power"}},
          {"id":"control","type":"section","title":"回路控制","opt":{"note":"分闸会让整条回路断电，请先确认现场"}},
          {"id":"relay","type":"switch","size":"2x1","icon":"chip","bind":{"value":"valve.relay"}},
          {"id":"replaced","type":"gauge","size":"1x1","title":"不认识的组件换成数值卡","bind":{"value":"valve.pressure"}},
          {"id":"hologram","type":"hologram","title":"没有可以替代的组件"}
        ]}
        """

    private static let properties = Dictionary(
        uniqueKeysWithValues: [
            property("flow", "瞬时流量", "decimal", unit: "m³/h"),
            property("pressure", "管道压力", "decimal", unit: "MPa"),
            property("power", "电源", "string", options: "[ON,OFF]"),
            property("relay", "1 号回路接触器", "string", options: "[CLOSED,OPENED]"),
        ].map { ("valve.\($0.propertyCode)", $0) })

    /// 流量已经不在物模型里，接触器看不出哪个是打开
    private static let incomplete =
        properties
        .filter { $0.key != "valve.flow" }
        .merging(["valve.relay": property("relay", "1 号回路接触器", "string", options: "[COOL,HEAT]")]) { $1 }

    private static let values = ["valve.flow": "12.5", "valve.pressure": "0.32", "valve.power": "ON", "valve.relay": "OPENED"]

    private static func property(_ code: String, _ name: String, _ datatype: String, unit: String? = nil, options: String? = nil) -> Property {
        Property(
            propertyCode: code, propertyName: name, datatype: datatype, enumlist: options,
            min: nil, max: nil, step: nil, unit: unit, method: options == nil ? "RE" : "RW"
        )
    }
}

#Preview("正常") { PanelPreview() }
#Preview("缺数据") { PanelPreview(scene: .missing) }
#Preview("只读") { PanelPreview(scene: .readOnly) }
#Preview("执行失败") { PanelPreview(reply: .failed) }
#Preview("没有回应") { PanelPreview(reply: .timeout) }
#Preview("深色") { PanelPreview().preferredColorScheme(.dark) }
#Preview("最大字号") { PanelPreview().dynamicTypeSize(.accessibility5) }
#endif
