package com.mqttsnet.thinglinks.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.auth.AuthError
import com.mqttsnet.thinglinks.feature.auth.authError
import com.mqttsnet.thinglinks.ui.Submission
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInState(
    val mobile: String = "",
    val mobileInvalid: Boolean = false,
    /** 最近一次把验证码发给了哪个手机号 */
    val sentTo: String = "",
    /** 正在填写验证码，否则在填写手机号 */
    val verifying: Boolean = false,
    val code: String = "",
    val codeError: String? = null,
    /** 多少秒后可以重新发送 */
    val countdown: Int = 0,
)

/** 登录成功后由根页面切换，这里不跳转 */
class SignInViewModel(private val client: ThingLinks) : ViewModel() {
    /** 因为登录失效才回到这里，要说明原因 */
    val expired = client.sessionExpired
    private val mutableState = MutableStateFlow(SignInState())
    val state = mutableState.asStateFlow()
    val submission = Submission(viewModelScope, ::handleWrongCode)
    private var timer: Job? = null

    fun setMobile(mobile: String) {
        if (submission.pending.value == null) mutableState.update { it.copy(mobile = mobile, mobileInvalid = false) }
    }

    fun changeMobile() = mutableState.update { it.copy(verifying = false) }

    fun sendCode() {
        val current = state.value
        when {
            !MOBILE.matches(current.mobile) -> mutableState.update { it.copy(mobileInvalid = true) }
            // 刚给这个手机号发过，直接去填写
            current.mobile == current.sentTo && current.countdown > 0 -> mutableState.update { it.copy(verifying = true) }
            else -> submission.launch(SEND) {
                client.auth.sendCode(current.mobile)
                mutableState.update { it.copy(sentTo = current.mobile, verifying = true, code = "", codeError = null) }
                startCountdown()
            }
        }
    }

    fun setCode(code: String) {
        if (submission.pending.value != null) return
        mutableState.update { it.copy(code = code, codeError = null) }
        if (code.length == CODE_LENGTH) signIn()
    }

    fun signIn() = submission.launch(SIGN_IN) { client.auth.signIn(state.value.sentTo, state.value.code) }

    private fun startCountdown() {
        timer?.cancel()
        timer = viewModelScope.launch {
            for (left in RESEND_SECONDS downTo 0) {
                mutableState.update { it.copy(countdown = left) }
                delay(1.seconds)
            }
        }
    }

    private fun handleWrongCode(error: ApiException): Boolean {
        val wrong = error.authError == AuthError.WRONG_CODE
        if (wrong) mutableState.update { it.copy(code = "", codeError = error.message) }
        return wrong
    }

    companion object {
        const val SEND = "send"
        const val SIGN_IN = "signIn"
        const val CODE_LENGTH = 6
        private const val RESEND_SECONDS = 60
        private val MOBILE = Regex("^1\\d{10}$")
    }
}
