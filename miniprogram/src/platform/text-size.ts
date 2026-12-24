import { appInfo } from './app-info'

/** 微信在 iOS 上的标准字号，安卓是 16。按大的算，标准字号不会被放大 */
const STANDARD = 17
/** 微信最大的一档，界面按它检查过 */
const MAX = 1.65

/** 字号是标准的几倍。微信直接给出倍率，其他平台只给字号，H5 没有。用户调小时不缩小，否则看不清 */
export function textScale() {
  const { fontSizeScaleFactor, hostFontSizeSetting, fontSizeSetting } = appInfo()
  return Math.min(MAX, Math.max(1, fontSizeScaleFactor ?? (hostFontSizeSetting ?? fontSizeSetting ?? STANDARD) / STANDARD))
}
