import Foundation
@preconcurrency import Shared
import Testing

@testable import ThingLinks

@Suite("设备面板")
@MainActor
struct PanelTests {
    private let commands = PanelCommands()

    @Test("执行中的命令不能重复下发")
    func noRepeat() async throws {
        var sent = 0
        for _ in 1...3 {
            commands.run("valve.power", timeout: .seconds(5)) {
                sent += 1
                try await Task.sleep(for: .milliseconds(20))
            }
        }
        #expect(commands.states["valve.power"] == .waiting)
        try await settle("valve.power")
        #expect(sent == 1)
        #expect(commands.states["valve.power"] == .success)
    }

    @Test("设备没有回应时是超时，晚到的结果不算")
    func timeout() async throws {
        commands.run("valve.power", timeout: .milliseconds(20)) { try await Task.sleep(for: .milliseconds(60)) }
        try await settle("valve.power")
        #expect(commands.states["valve.power"] == .timeout)
        try await Task.sleep(for: .milliseconds(80))
        #expect(commands.states["valve.power"] == .timeout)
    }

    @Test("失败后设备上报了新的值，就不再提示")
    func reported() async throws {
        commands.run("valve.power", timeout: .seconds(5)) { throw URLError(.timedOut) }
        try await settle("valve.power")
        #expect(commands.states["valve.power"] == .failed)
        commands.reported(["valve.power"])
        #expect(commands.states["valve.power"] == nil)
    }

    @Test("只读、没有权限、属性已经删掉时都不能操作")
    func readOnly() {
        #expect(!context().readOnly)
        #expect(context(controllable: false).readOnly)
        #expect(context(method: "RE").readOnly)
        #expect(context(properties: [:]).readOnly)
    }

    @Test("不能操作时不下发命令")
    func send() {
        var sent: [String] = []
        context { command, _ in sent.append(command) }.send("valve.power", ["power": "ON"])
        context(controllable: false) { command, _ in sent.append(command) }.send("valve.power", ["power": "OFF"])
        #expect(sent == ["valve.power"])
    }

    @Test("没有标题时用属性名称，没有数据时没有值")
    func content() {
        #expect(context().title == "电源")
        #expect(context().value() == nil)
        #expect(context(values: ["valve.power": "ON"]).value() == "ON")
    }

    private func context(
        controllable: Bool = true,
        method: String = "RW",
        properties: [String: Property]? = nil,
        values: [String: String] = [:],
        run: @escaping (String, [String: String]) -> Void = { _, _ in }
    ) -> PanelContext {
        let power = Property(propertyCode: "power", propertyName: "电源", datatype: "string", enumlist: "[ON,OFF]", min: nil, max: nil, step: nil, unit: nil, method: method)
        let panel = #"{"schema":"tl-panel/1","items":[{"id":"p","type":"switch","bind":{"value":"valve.power"}}]}"#
        return PanelContext(
            item: Panels.shared.parse(text: panel, language: "zh-CN")![0],
            properties: properties ?? ["valve.power": power],
            values: values,
            controllable: controllable,
            states: commands.states,
            run: run
        )
    }

    private func settle(_ command: String) async throws {
        while commands.states[command] == .waiting { try await Task.sleep(for: .milliseconds(5)) }
    }
}
