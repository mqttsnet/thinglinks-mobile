import { useMutation, useQuery } from '@tanstack/vue-query'
import { capabilities } from '@/capabilities'
import { thinglinks } from '@/client'
import { valueOf } from '@/ui/capability'
import { toastError } from '@/ui/feedback'
import { authErrorOf } from './errors'

/** 绑定手机号用的票据只放在内存里，不写进页面地址 */
let bindTicket = ''

export function useWechatSignIn() {
  /** 登录前的公共配置，和用户、企业都无关 */
  const { data: appId, refetch } = useQuery({
    queryKey: ['wechat-app'],
    // 查询结果不能是 undefined
    queryFn: async ({ signal }) => (await thinglinks.auth.wechatApp(signal)) ?? null,
    enabled: capabilities.wechat.available,
  })

  const { mutate, isPending } = useMutation({
    async mutationFn(app: string) {
      const authCode = valueOf(await capabilities.wechat.authorize())
      return authCode === undefined ? undefined : thinglinks.auth.signInWithWechat(app, authCode)
    },
    onSuccess(ticket) {
      if (!ticket) return
      bindTicket = ticket.bindTicket
      uni.navigateTo({ url: '/pages-account/bind-mobile/index' })
    },
    onError(error) {
      toastError(error)
      if (authErrorOf(error) === 'not-enabled') refetch()
    },
  })

  return { appId, signIn: () => appId.value && mutate(appId.value), signingIn: isPending }
}

/** 票据过期时回到登录页重新授权，其他错误留在原页重试 */
export const useBindMobile = () => useMutation({
  mutationFn: (phoneCode: string) => thinglinks.auth.bindWechat(bindTicket, phoneCode),
  async onError(error) {
    if (authErrorOf(error) === 'ticket-expired') await uni.navigateBack()
    toastError(error)
  },
})
