import { useMutation } from '@tanstack/vue-query'
import { onUnmounted, ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { useThingLinks } from '@/thinglinks'
import { authErrorOf } from './errors'

const MOBILE = /^1\d{10}$/
const RESEND_SECONDS = 60

function useCountdown() {
  const seconds = ref(0)
  let timer: ReturnType<typeof setInterval> | undefined
  const stop = () => clearInterval(timer)

  /** 按结束时间计算，切到后台再回来也准确 */
  function start(total: number) {
    const end = Date.now() + total * 1000
    const update = () => {
      seconds.value = Math.max(0, Math.ceil((end - Date.now()) / 1000))
      if (!seconds.value) stop()
    }
    stop()
    timer = setInterval(update, 1000)
    update()
  }

  onUnmounted(stop)
  return { seconds, start }
}

/** 手机号加验证码登录。成功后登录态改变，由 app/session-change.ts 统一回首页 */
export function useSmsSignIn() {
  const { auth } = useThingLinks()
  const mobile = ref('')
  const mobileError = ref('')
  const code = ref('')
  const codeError = ref('')
  /** 验证码发给了哪个号码 */
  const sentTo = ref('')
  const step = ref<'mobile' | 'code'>('mobile')
  const { seconds, start } = useCountdown()

  const send = useMutation({
    mutationFn: (target: string) => auth.sendCode(target),
    onSuccess(_, target) {
      sentTo.value = target
      code.value = ''
      codeError.value = ''
      step.value = 'code'
      start(RESEND_SECONDS)
    },
  })

  const signIn = useMutation({
    mutationFn: () => auth.signIn(sentTo.value, code.value),
    meta: { silent: true },
    onError(error) {
      codeError.value = error.message
      if (authErrorOf(error) === 'wrong-code') code.value = ''
    },
  })

  function requestCode() {
    if (!MOBILE.test(mobile.value)) mobileError.value = t('auth.mobile.invalid')
    // 刚给这个号码发过，验证码还能用
    else if (mobile.value === sentTo.value && seconds.value) step.value = 'code'
    else send.mutate(mobile.value)
  }

  function submit() {
    if (!signIn.isPending.value) signIn.mutate()
  }

  watch(mobile, () => { mobileError.value = '' })
  watch(code, (value) => {
    if (value) codeError.value = ''
    if (value.length === 6) submit()
  })

  return {
    mobile,
    mobileError,
    code,
    codeError,
    sentTo,
    step,
    seconds,
    sending: send.isPending,
    signingIn: signIn.isPending,
    requestCode,
    resend: () => send.mutate(sentTo.value),
    submit,
  }
}
