import Foundation
@preconcurrency import Shared

/// 传给面板组件的全部内容。组件只从这里取数据和下发命令，不发请求，不读登录态
@MainActor
struct PanelContext {
    let item: PanelItem
    let properties: [String: Property]
    let values: [String: String]
    let controllable: Bool
    let states: [String: CommandState]
    let run: (_ command: String, _ params: [String: String]) -> Void

    /// 绑定的属性可能已经从物模型里删掉，这时返回 nil
    func property(_ slot: String = "value") -> Property? {
        item.bind[slot].flatMap { properties[$0] }
    }

    /// 没有绑定、没有数据、类型不对时都返回 nil，界面显示“—”
    func value(_ slot: String = "value") -> String? {
        guard let path = item.bind[slot], let property = properties[path] else { return nil }
        guard let value = values[path]?.trimmingCharacters(in: .whitespacesAndNewlines), !value.isEmpty else { return nil }
        let isNumber = ["int", "decimal"].contains(property.datatype) && property.options.isEmpty
        return isNumber && Double(value)?.isFinite != true ? nil : value
    }

    /// 没有权限、设备离线，或者绑定的属性只能读、已经不在物模型里
    var readOnly: Bool {
        guard controllable else { return true }
        // 只绑定命令的组件没有 value
        guard item.bind["value"] != nil else { return false }
        return property().map { $0.control() == .readonly } ?? true
    }

    /// 写属性时，命令是 `服务编码.属性编码`，参数是属性编码和新的值；执行命令时，命令是 `cmd:服务编码.命令编码`
    func send(_ command: String, _ params: [String: String] = [:]) {
        guard !readOnly else { return Log.shared.warn(tag: "panel", message: "只读，没有执行：\(command)", error: nil) }
        run(command, params)
    }

    func state(_ slot: String = "value") -> CommandState? {
        item.bind[slot].flatMap { states[$0] }
    }

    /// 没有配置标题时用属性名称
    var title: String {
        item.title ?? property()?.propertyName ?? property()?.propertyCode ?? String(localized: "panel.noValue")
    }
}
