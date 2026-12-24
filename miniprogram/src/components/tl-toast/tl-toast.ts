const DURATION = 2_000

/** 短提示，对应 iOS 和安卓的 TLToast。用系统自带的，页面以外也能调用，不挡住操作。最多两行 */
export const toast = (title: string) => uni.showToast({ title, icon: 'none', duration: DURATION })
