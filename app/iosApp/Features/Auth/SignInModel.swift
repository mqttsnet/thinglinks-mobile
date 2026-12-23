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
    private var sentTo: String?
    let submit = SubmitState()

    func sendCode(_ client: ThingLinks) async {
        guard mobile.wholeMatch(of: /1[0-9]{10}/) != nil else {
            mobileError = String(localized: "auth.mobile.invalid")
            return
        }
        // 返回修改后又填了同一个号码：验证码还在有效期内，直接回到输入验证码
        if mobile != sentTo || resendAt <= .now {
            guard await submit.run({ try await client.auth.sendCode(mobile: mobile) }) else { return }
            sentTo = mobile
            resendAt = .now + 60
        }
        code = ""
        codeError = nil
        step = .code
    }

    func signIn(_ client: ThingLinks) async {
        await submit.run {
            do {
                try await client.auth.signIn(mobile: mobile, code: code)
            } catch let error where error.apiException?.isWrongCode == true {
                code = ""
                codeError = error.displayMessage
            }
        }
    }

    func changeMobile() {
        step = .mobile
    }
}

private extension ApiException {
    /// 登录接口的 -9 表示验证码错误
    var isWrongCode: Bool { kind == .business && code?.intValue == -9 }
}
