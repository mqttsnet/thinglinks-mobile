/** 小程序运行在哪个 App 里，H5 是 undefined。条件编译只允许出现在 platform 目录 */
export function hostApp(): 'weixin' | 'alipay' | 'toutiao' | undefined {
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
