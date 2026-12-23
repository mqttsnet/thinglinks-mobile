/**
 * 扫码没有拿到内容的原因：
 * - cancelled：用户自己关掉的，不用提示
 * - denied：在小程序里拒绝了相机权限，去小程序的设置页打开
 * - system-denied：手机系统没有允许宿主 App 使用相机，去系统设置打开
 * - unsupported：这台设备或这个平台不能扫码，以及其他说不清的失败
 */
export type ScanFailure = 'cancelled' | 'denied' | 'system-denied' | 'unsupported'
export type ScanResult = { text: string } | { failure: ScanFailure }

/** 各平台失败时的写法不同：微信和抖音看 errMsg，支付宝取消时是错误码 10 */
export function scanFailureOf(error: unknown): ScanFailure {
  const { errMsg = '', errorMessage = '', error: code } = (error ?? {}) as { errMsg?: string, errorMessage?: string, error?: number | string }
  const message = `${errMsg} ${errorMessage}`
  if (`${code}` === '10' || /cancel|取消/i.test(message)) return 'cancelled'
  if (/system.*(?:deny|denied)/i.test(message)) return 'system-denied'
  return /deny|denied|unauthorized/i.test(message) ? 'denied' : 'unsupported'
}

export const scanQrCode = () => new Promise<ScanResult>((resolve) => {
  uni.scanCode({
    onlyFromCamera: false,
    scanType: ['qrCode'],
    success: ({ result }) => resolve({ text: result }),
    fail: error => resolve({ failure: scanFailureOf(error) }),
  })
})

/** 打开能允许相机权限的设置页 */
export function openCameraSettings(failure: 'denied' | 'system-denied') {
  // 低版本基础库没有打开系统设置的接口
  if (failure === 'system-denied' && typeof uni.openAppAuthorizeSetting === 'function') uni.openAppAuthorizeSetting({})
  else uni.openSetting({})
}
