import Foundation
import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class SignInModel {
    enum Step { case mobile, code }

    private(set) var step = Step.mobile
    var mobile = "" { didSet { mobileError = nil } }
    var code = "" { didSet { if !code.isEmpty { codeError = nil } } }
    private(set) var mobileError: String?
    private(set) var codeError: String?
    private(set) var resendAt = Date.distantPast
    /// 验证码实际发给了哪个手机号，登录时用它，不用输入框里的
    private(set) var sentTo = ""
    let submit = SubmitState()

    func sendCode(_ client: ThingLinks) async {
        guard mobile.wholeMatch(of: /1[0-9]{10}/) != nil else {
            mobileError = String(localized: "auth.mobile.invalid")
            return
        }
        // 返回修改后又填了同一个号码：验证码还在有效期内，直接回到输入验证码
        if mobile != sentTo || resendAt <= .now {
            let target = mobile
            guard await submit.run({ try await client.auth.sendCode(mobile: target) }) else { return }
            sentTo = target
            resendAt = .now + 60
        }
        code = ""
        codeError = nil
        step = .code
    }

    func signIn(_ client: ThingLinks) async {
        await submit.run {
            do {
                try await client.auth.signIn(mobile: sentTo, code: code)
            } catch let error where error.apiException?.authError == .wrongCode {
                code = ""
                codeError = error.displayMessage
            }
        }
    }

    func changeMobile() {
        step = .mobile
    }
}
