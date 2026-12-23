/** 各平台的一次性登录凭证，交给服务端换取身份。条件编译只允许出现在 platform 目录。 */
export type LoginProvider = 'weixin' | 'alipay' | 'toutiao'

export function loginProvider(): LoginProvider | undefined {
  // #ifdef MP-WEIXIN
  return 'weixin'
  // #endif
  // #ifdef MP-ALIPAY
  return 'alipay'
  // #endif
  // #ifdef MP-TOUTIAO
  return 'toutiao'
  // #endif
  return undefined
}

export function requestLoginCode(): Promise<string> {
  const provider = loginProvider()
  if (!provider) return Promise.reject(new Error('当前平台不支持快捷登录'))
  return new Promise((resolve, reject) => {
    // 官方类型还没有收录抖音
    uni.login({ provider: provider as UniApp.LoginOptions['provider'], success: ({ code }) => resolve(code), fail: reject })
  })
}
