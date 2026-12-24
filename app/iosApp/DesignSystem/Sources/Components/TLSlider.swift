import SwiftUI

/// 滑块。拖动时只告诉外面用来显示，松手才算确定。旁边要另外写名称和数值
public struct TLSlider: View {
    private let label: String
    private let value: Double
    private let min: Double
    private let max: Double
    private let step: Double
    private let unit: String
    private let changing: (Double) -> Void
    private let commit: (Double) -> Void
    @State private var dragged: Double?

    /// - Parameters:
    ///   - label: 只给读屏用，和 `unit` 一起读出来
    ///   - changing: 拖动中，还没有确定
    ///   - commit: 松手，或者用读屏调了一步
    public init(
        _ label: String,
        value: Double,
        min: Double,
        max: Double,
        step: Double = 1,
        unit: String = "",
        changing: @escaping (Double) -> Void = { _ in },
        commit: @escaping (Double) -> Void
    ) {
        self.label = label
        self.value = value
        self.min = min
        self.max = max
        self.step = step
        self.unit = unit
        self.changing = changing
        self.commit = commit
    }

    public var body: some View {
        // 不把步长交给系统：新系统会画出每一格的刻度
        Slider(value: Binding { position } set: { drag(to: $0) }, in: isValid ? min ... max : 0 ... 1) { editing in
            if !editing { release() }
        }
        .tint(.brandFill)
        // 系统的滑块只读比例，换成自己的才读得出数值和单位
        .accessibilityElement()
        .accessibilityLabel(label)
        .accessibilityValue(Text(verbatim: "\(position.formatted(.number.precision(.fractionLength(0 ... 6)).grouping(.never)))\(unit)"))
        .accessibilityAdjustableAction { direction in
            switch direction {
            case .increment: move(by: 1)
            case .decrement: move(by: -1)
            @unknown default: break
            }
        }
        .disabled(!isValid)
    }

    /// 物模型里的范围可能写错
    private var isValid: Bool { max > min && step > 0 }
    private var position: Double { isValid ? Swift.min(Swift.max(dragged ?? value, min), max) : 0 }

    private func drag(to value: Double) {
        let next = snapped(((value - min) / step).rounded())
        guard next != dragged else { return }
        dragged = next
        changing(next)
    }

    private func release() {
        guard let dragged else { return }
        self.dragged = nil
        if dragged != value { commit(dragged) }
    }

    private func move(by steps: Double) {
        let next = snapped(((position - min) / step).rounded() + steps)
        if next != value { commit(next) }
    }

    /// 第几步对应的值。最后一步可以短一些，保证能到最大值；小数相加有误差，所以要取整
    private func snapped(_ index: Double) -> Double {
        let scale = 1_000_000.0
        return ((Swift.min(Swift.max(min + index * step, min), max)) * scale).rounded() / scale
    }
}

private struct Samples: View {
    @State private var brightness = 40.0
    @State private var shown = 40.0

    var body: some View {
        VStack(alignment: .leading) {
            Text("亮度 \(shown.formatted())%")
            TLSlider("亮度", value: brightness, min: 0, max: 100, unit: "%", changing: { shown = $0 }) { brightness = $0 }
            Text("温度 21.5℃")
            TLSlider("温度", value: 21.5, min: 16, max: 30, step: 0.5, unit: "℃") { _ in }
            Text("不可用")
            TLSlider("不可用", value: 3, min: 0, max: 10) { _ in }.disabled(true)
        }
        .padding()
        .background(Color.surfacePage)
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
