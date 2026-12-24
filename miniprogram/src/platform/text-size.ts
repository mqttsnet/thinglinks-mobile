import { appInfo } from './app-info'

/** 用户在宿主 App 里调大了字号。标准字号是 16 左右，各平台分的档不同 */
const LARGE = 20

/** H5 没有这个设置 */
export function isLargeText() {
  const { hostFontSizeSetting, fontSizeSetting } = appInfo()
  return (hostFontSizeSetting ?? fontSizeSetting ?? 0) >= LARGE
}
