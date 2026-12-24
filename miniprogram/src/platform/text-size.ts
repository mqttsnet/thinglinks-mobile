/** 用户在宿主 App 里调大了字号。标准字号是 16 左右，各平台分的档不同 */
const LARGE = 20

export function isLargeText() {
  // 低版本基础库没有这个接口，H5 没有这个设置
  const info = typeof uni.getAppBaseInfo === 'function' ? uni.getAppBaseInfo() as { fontSizeSetting?: number, hostFontSizeSetting?: number } : {}
  return (info.hostFontSizeSetting ?? info.fontSizeSetting ?? 0) >= LARGE
}
