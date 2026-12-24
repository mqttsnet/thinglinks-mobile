import SwiftUI

/// 数字验证码。整体是一个输入框，系统才能自动填充短信里的验证码
public struct TLCodeField: View {
    @Binding private var code: String
    private let length: Int
    private let error: String?
    @FocusState private var focused: Bool

    public init(_ code: Binding<String>, length: Int = 6, error: String? = nil) {
        _code = code
        self.length = length
        self.error = error
    }

    public var body: some View {
        let label = Text("codeField.label \(length)", bundle: .module)
        TextField(text: $code, prompt: Text(verbatim: "")) { label }
        .font(.title2.monospacedDigit())
        .kerning(code.isEmpty ? 0 : TLSize.space2)
        .multilineTextAlignment(.center)
        .keyboardType(.numberPad)
        .textContentType(.oneTimeCode)
        .focused($focused)
        .accessibilityLabel(label)
        .modifier(FieldPlaceholder(text: label.font(.title2.monospacedDigit()), visible: code.isEmpty, alignment: .center))
        .modifier(FieldChrome(error: error, focused: focused))
        .onChange(of: code) { _, value in
            let digits = String(value.filter { $0.isASCII && $0.isNumber }.prefix(length))
            if digits != value { code = digits }
        }
    }
}

#Preview {
    @Previewable @State var empty = ""
    @Previewable @State var code = "123456"
    VStack(spacing: TLSize.space5) {
        TLCodeField($empty)
        TLCodeField($code)
        TLCodeField($code, error: "验证码不正确")
    }
    .padding()
    .background(Color.surfacePage)
}
