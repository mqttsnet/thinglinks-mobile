import { useMutation, useQuery } from '@tanstack/vue-query'
import { navigate } from '@/navigation'
import { capabilities } from '@/platform/capabilities'
import { useThingLinks } from '@/thinglinks'
import { valueOf } from '@/ui/capability'
import { toastError } from '@/ui/feedback'
import { authErrorOf } from './errors'

/** 绑定手机号用的票据只放在内存里，不写进页面地址 */
let bindTicket = ''

export function useWechatSignIn() {
  const { auth } = useThingLinks()
  /** 登录前的公共配置，和用户、企业都无关 */
  const { data: appId, refetch } = useQuery({
    queryKey: ['wechat-app'],
    // 查询结果不能是 undefined
    queryFn: async ({ signal }) => (await auth.wechatApp(signal)) ?? null,
    enabled: capabilities.wechat.available,
  })

  const { mutate, isPending } = useMutation({
    async mutationFn(app: string) {
      const authCode = valueOf(await capabilities.wechat.authorize())
      return authCode === undefined ? undefined : auth.signInWithWechat(app, authCode)
    },
    onSuccess(ticket) {
      if (!ticket) return
      bindTicket = ticket.bindTicket
      navigate('account/bind-mobile')
    },
    onError(error) {
      if (authErrorOf(error) === 'not-enabled') refetch()
    },
  })

  return { appId, signIn: () => appId.value && mutate(appId.value), signingIn: isPending }
}

/** 票据过期时回到登录页重新授权，其他错误留在原页重试 */
export function useBindMobile() {
  const { auth } = useThingLinks()
  return useMutation({
    mutationFn: (phoneCode: string) => auth.bindWechat(bindTicket, phoneCode),
    // 先返回再提示，否则提示会被页面切换盖掉
    meta: { silent: true },
    async onError(error) {
      if (authErrorOf(error) === 'ticket-expired') await uni.navigateBack()
      toastError(error)
    },
  })
}
