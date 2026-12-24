/** 平台接口失败时给的内容：微信和抖音写在 errMsg，支付宝写在 errorMessage 和错误码里 */
export function failureOf(error: unknown) {
  const { errMsg = '', errorMessage = '', error: code } = (error ?? {}) as { errMsg?: string, errorMessage?: string, error?: number | string }
  const message = `${errMsg} ${errorMessage}`
  return { message, code: `${code}`, cancelled: /cancel|取消/i.test(message) }
}
