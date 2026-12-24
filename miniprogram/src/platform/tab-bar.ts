/**
 * 不显示平台自带的标签栏：它不能改顺序，也不能只去掉其中一个。
 * pages.config.ts 里已经关掉了，这里照顾不认识那个配置的低版本和 H5。已经关掉时会失败，不用管
 */
export const hideNativeTabBar = () => uni.hideTabBar({ animation: false, fail: () => undefined })
