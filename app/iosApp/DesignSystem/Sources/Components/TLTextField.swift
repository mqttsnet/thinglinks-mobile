import SwiftUI

public struct TLTextField: View {
    public enum Keyboard: Sendable { case text, number }

    private let label: String
    @Binding private var text: String
    private let placeholder: String
    private let error: String?
    private let keyboard: Keyboard
    private let maxLength: Int?
    private let multiline: Bool
    @FocusState private var focused: Bool

    public init(
        _ label: String,
        text: Binding<String>,
        placeholder: String = "",
        error: String? = nil,
        keyboard: Keyboard = .text,
        maxLength: Int? = nil,
        multiline: Bool = false
    ) {
        self.label = label
        _text = text
        self.placeholder = placeholder
        self.error = error
        self.keyboard = keyboard
        self.maxLength = maxLength
        self.multiline = multiline
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: TLSize.space2) {
            Text(label).font(.subheadline).foregroundStyle(Color.textSecondary).accessibilityHidden(true)
            TextField(label, text: $text, prompt: Text(verbatim: ""), axis: multiline ? .vertical : .horizontal)
                .lineLimit(multiline ? 3 ... 8 : 1 ... 1)
                .keyboardType(keyboard == .number ? .numberPad : .default)
                .focused($focused)
                .accessibilityLabel(label)
                .accessibilityHint(placeholder)
                .modifier(FieldPlaceholder(text: Text(verbatim: placeholder), visible: text.isEmpty, alignment: multiline ? .topLeading : .leading))
                .modifier(FieldChrome(error: error, focused: focused))
        }
        .contentShape(.rect)
        .onTapGesture { focused = true }
        .onChange(of: text) { _, value in
            let allowed = keyboard == .number ? value.filter { $0.isASCII && $0.isNumber } : value
            let limited = maxLength.map { String(allowed.prefix($0)) } ?? allowed
            if limited != value { text = limited }
        }
    }
}

#Preview {
    @Previewable @State var mobile = "138"
    @Previewable @State var remark = ""
    VStack(spacing: TLSize.space5) {
        TLTextField("手机号", text: $mobile, placeholder: "请输入手机号", keyboard: .number, maxLength: 11)
        TLTextField("手机号", text: $mobile, error: "请输入正确的手机号", keyboard: .number, maxLength: 11)
        TLTextField("备注（选填）", text: $remark, maxLength: 500, multiline: true)
        TLTextField("不可用", text: $remark).disabled(true)
    }
    .padding()
    .background(Color.surfacePage)
}
