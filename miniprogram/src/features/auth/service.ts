import type { CancelSignal } from '@/core/abort'
import type { Session } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'
import { ApiError } from '@/core/api-error'
import { sessionOf } from '@/core/service'

/** 第一次用微信登录，还没有绑定手机号。票据 10 分钟内有效 */
export interface BindTicket { bindTicket: string, bindExpire?: number }

type SignInReply = Session | (BindTicket & { token?: undefined })

/** 手机号和微信登录。没有注册过的手机号，验证通过后由服务端自动创建账号。 */
export function createAuthService({ request, store }: ServiceContext) {
  function accept(reply: SignInReply): BindTicket | undefined {
    if (!reply.token) return { bindTicket: (reply as BindTicket).bindTicket, bindExpire: (reply as BindTicket).bindExpire }
    store.set(sessionOf(reply as Session))
    return undefined
  }

  return {
    /** 发送 6 位验证码，服务端限制 60 秒一次。没收到答复时短信可能已经发出，所以不自动再试 */
    sendCode: (mobile: string) => request<unknown>('GET', '/oauth/anyTenant/sendSmsCode', { query: { mobile, templateCode: 'MOBILE_LOGIN' }, retries: false }),

    /** 成功后登录态已保存。还没有企业的用户，登录态里没有企业 */
    async signIn(mobile: string, code: string) {
      accept(await request<Session>('POST', '/oauth/anyTenant/login', { body: { grantType: 'MOBILE', mobile, code } }))
    },

    /** 后台启用的微信小程序应用，没有启用时返回 undefined，页面不显示微信登录 */
    async wechatApp(signal?: CancelSignal): Promise<string | undefined> {
      const options = await request<{ socialApps?: { platform: string, appId: string }[] }>('GET', '/oauth/anyTenant/loginOptions', { query: { platform: 'WECHAT_MINI' }, signal })
      return options.socialApps?.find(app => app.platform === 'WECHAT_MINI')?.appId
    },

    /** 返回票据表示还没有登录，要先绑定手机号 */
    async signInWithWechat(appId: string, authCode: string) {
      return accept(await request<SignInReply>('POST', '/oauth/anyTenant/login', { body: { grantType: 'SOCIAL', platform: 'WECHAT_MINI', appId, authCode } }))
    },

    /** @param phoneCode 微信返回的手机号凭证 */
    async bindWechat(bindTicket: string, phoneCode: string) {
      accept(await request<Session>('POST', '/oauth/anyTenant/social/bind', { body: { bindTicket, phoneCode } }))
    },

    /** 通知服务端失败也要退出，最多等 3 秒，否则断网时用户会卡在这里 */
    async signOut() {
      try {
        await Promise.race([request('POST', '/oauth/anyUser/logout'), new Promise(resolve => setTimeout(resolve, 3_000))])
      }
      catch (error) {
        if (!(error instanceof ApiError)) throw error
      }
      finally {
        store.set(undefined)
      }
    },
  }
}
