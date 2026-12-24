import SwiftUI

/// 开关。旁边要另外写文字
public struct TLSwitch: View {
    private let label: String
    @Binding private var isOn: Bool
    private let waiting: Bool

    /// - Parameters:
    ///   - label: 只给读屏用
    ///   - waiting: 还没有结果，这时不能点，位置不变
    public init(_ label: String, isOn: Binding<Bool>, waiting: Bool = false) {
        self.label = label
        _isOn = isOn
        self.waiting = waiting
    }

    public var body: some View {
        Toggle(label, isOn: $isOn)
            .labelsHidden()
            .tint(.brandFill)
            .disabled(waiting)
            .overlay(alignment: isOn ? .trailing : .leading) {
                // 落在滑块上。开关不随字号变大，它也不变
                if waiting { ProgressView().controlSize(.mini).dynamicTypeSize(.large).padding(.horizontal, 10).accessibilityHidden(true) }
            }
    }
}

private struct Samples: View {
    @State private var isOn = true

    var body: some View {
        VStack {
            TLSwitch("电源", isOn: $isOn)
            TLSwitch("等待中", isOn: .constant(true), waiting: true)
            TLSwitch("等待中", isOn: .constant(false), waiting: true)
            TLSwitch("不可用", isOn: .constant(true)).disabled(true)
        }
        .padding()
        .background(Color.surfacePage)
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
