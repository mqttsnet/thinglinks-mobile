import DesignSystem
import SwiftUI

struct SignInScreen: View {
    @Environment(AppModel.self) private var app
    @State private var model = SignInModel()
    @FocusState private var codeFocused: Bool

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: TLSize.space6) {
                VStack(alignment: .leading, spacing: TLSize.space2) {
                    Text("auth.signIn.title")
                        .font(.largeTitle.bold())
                        .foregroundStyle(Color.textPrimary)
                        .accessibilityAddTraits(.isHeader)
                    subtitle.font(.subheadline).foregroundStyle(Color.textSecondary)
                }
                switch model.step {
                case .mobile: mobileForm
                case .code: codeForm
                }
            }
            .padding(.horizontal, TLSize.space6)
            .padding(.vertical, TLSize.space8)
        }
        .scrollBounceBehavior(.basedOnSize)
        .scrollDismissesKeyboard(.interactively)
        .background(Color.surfacePage)
        .messageAlert(Bindable(model.submit).message)
    }

    private var subtitle: Text {
        switch model.step {
        case .mobile: Text("auth.signIn.subtitle")
        case .code: Text("auth.code.sent \(model.mobile)")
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
        TLButton(String(localized: "auth.code.send"), loading: model.submit.running, fullWidth: true) {
            Task { await model.sendCode(app.client) }
        }
    }

    @ViewBuilder
    private var codeForm: some View {
        TLCodeField($model.code, error: model.codeError)
            .focused($codeFocused)
            .onAppear { codeFocused = true }
            .onChange(of: model.code) { _, code in
                if code.count == 6 { signIn() }
            }
        TLButton(String(localized: "auth.signIn.title"), loading: model.submit.running, fullWidth: true, press: signIn)
            .disabled(model.code.count < 6)
        VStack(spacing: TLSize.space2) {
            resend
            Button { model.changeMobile() } label: { Text("auth.mobile.change").frame(minHeight: 44) }
        }
        .font(.subheadline)
        .frame(maxWidth: .infinity)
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
