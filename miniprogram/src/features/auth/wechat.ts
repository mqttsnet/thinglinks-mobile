import { useMutation, useQuery } from '@tanstack/vue-query'
import { thinglinks } from '@/client'
import { ApiError } from '@/core/api-client'
import { loginProvider, requestLoginCode } from '@/platform/login'
import { toastError } from '@/ui/feedback'

/** 服务端的错误码，见 docs/app-login-api.md */
const NOT_ENABLED = 100200004
const TICKET_EXPIRED = 100200006
const hasCode = (error: unknown, code: number) => error instanceof ApiError && error.code === code

/** 绑定手机号用的票据只放在内存里，不写进页面地址 */
let bindTicket = ''

export function useWechatSignIn() {
  /** 登录前的公共配置，和用户、企业都无关 */
  const { data: appId, refetch } = useQuery({
    queryKey: ['wechat-app'],
    // 查询结果不能是 undefined
    queryFn: async () => (await thinglinks.auth.wechatApp()) ?? null,
    enabled: loginProvider() === 'weixin',
  })

  const { mutate, isPending } = useMutation({
    mutationFn: async (app: string) => thinglinks.auth.signInWithWechat(app, await requestLoginCode()),
    onSuccess(ticket) {
      if (!ticket) return
      bindTicket = ticket.bindTicket
      uni.navigateTo({ url: '/pages-account/bind-mobile/index' })
    },
    onError(error) {
      toastError(error)
      if (hasCode(error, NOT_ENABLED)) refetch()
    },
  })

  return { appId, signIn: () => appId.value && mutate(appId.value), signingIn: isPending }
}

/** 票据过期时回到登录页重新授权，其他错误留在原页重试 */
export const useBindMobile = () => useMutation({
  mutationFn: (phoneCode: string) => thinglinks.auth.bindWechat(bindTicket, phoneCode),
  async onError(error) {
    if (hasCode(error, TICKET_EXPIRED)) await uni.navigateBack()
    toastError(error)
  },
})
