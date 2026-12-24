import DesignSystem
import SwiftUI

struct SignInScreen: View {
    @Environment(AppModel.self) private var app
    @State private var model = SignInModel()
    @FocusState private var codeFocused: Bool

    var body: some View {
        AccountScaffold(illustration: model.step == .mobile ? .signIn : .code, title: "auth.signIn.title", message: subtitle) {
            switch model.step {
            case .mobile: mobileForm
            case .code: codeForm
            }
        } footer: {
            EnvironmentBadge(environment: app.config.environment, version: app.config.version)
        }
        .dialog(message: Bindable(model.submit).message)
    }

    private var subtitle: Text {
        switch model.step {
        // 因为登录失效才回到这里时说明原因
        case .mobile: Text(app.client.sessionExpired ? "auth.expired" : "auth.signIn.subtitle")
        case .code: Text("auth.code.sent \(model.sentTo)")
        }
    }

    @ViewBuilder
    private var mobileForm: some View {
        TLTextField(
            String(localized: "auth.mobile.label"),
            text: $model.mobile,
            placeholder: String(localized: "auth.mobile.placeholder"),
            error: model.mobileError,
            keyboard: .number,
            maxLength: 11
        )
        .disabled(model.submit.running)
        TLButton(String(localized: "auth.code.send"), loading: model.submit.running, fullWidth: true) {
            Task { await model.sendCode(app.client) }
        }
    }

    @ViewBuilder
    private var codeForm: some View {
        TLCodeField(code, error: model.codeError)
            .focused($codeFocused)
            .onAppear { codeFocused = true }
        TLButton(String(localized: "auth.signIn.title"), loading: model.submit.running, fullWidth: true, press: signIn)
            .disabled(model.code.count < 6)
        VStack(spacing: TLSize.space2) {
            resend
            Button { model.changeMobile() } label: { Text("auth.mobile.change").frame(minHeight: 44) }
        }
        .font(.subheadline)
        .multilineTextAlignment(.center)
        .frame(maxWidth: .infinity)
    }

    /// 填满就提交。在写入时判断，不用 onChange：连续快速输入时它不一定触发
    private var code: Binding<String> {
        Binding { model.code } set: { value in
            let filled = value.count == 6 && value != model.code
            model.code = value
            if filled { signIn() }
        }
    }

    private var resend: some View {
        TimelineView(.periodic(from: .now, by: 1)) { context in
            let seconds = Int(model.resendAt.timeIntervalSince(context.date).rounded(.up))
            if seconds > 0 {
                Text("auth.code.countdown \(seconds)").monospacedDigit().foregroundStyle(Color.textSecondary).frame(minHeight: 44)
            } else {
                Button { Task { await model.sendCode(app.client) } } label: { Text("auth.code.resend").frame(minHeight: 44) }
            }
        }
        .disabled(model.submit.running)
    }

    private func signIn() {
        Task { await model.signIn(app.client) }
    }
}

#Preview { SignInScreen().environment(AppModel()) }
