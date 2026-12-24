import type { WechatService } from '@/core/capabilities'
import { UNSUPPORTED } from '@/core/capabilities'
import { resultOf } from './capability-result'
import { hostApp } from './host'

/**
 * 只有微信小程序可用。
 * 小程序不能由代码弹出分享，只能由用户点右上角菜单，或者点 open-type 为 share 的按钮，
 * 内容由页面的 onShareAppMessage 提供，所以 share 返回不支持。
 */
export const createWechatService = (): WechatService => hostApp() === 'weixin'
  ? { available: true, authorize: () => resultOf('微信授权', async () => (await uni.login({ provider: 'weixin' })).code), share: UNSUPPORTED.wechat.share }
  : UNSUPPORTED.wechat
