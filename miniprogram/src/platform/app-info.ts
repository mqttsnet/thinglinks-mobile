/** 字号的倍率只有微信有 */
interface AppInfo { language?: string, theme?: string, fontSizeSetting?: number, hostFontSizeSetting?: number, fontSizeScaleFactor?: number }

/** 宿主 App 的语言、深浅色和字号。低版本基础库没有 getAppBaseInfo */
export const appInfo = () => (typeof uni.getAppBaseInfo === 'function' ? uni.getAppBaseInfo() : uni.getSystemInfoSync()) as AppInfo
