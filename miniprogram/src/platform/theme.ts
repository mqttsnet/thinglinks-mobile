const [LIGHT = '', DARK = LIGHT] = import.meta.env.VITE_DANGER_COLORS.split(',')

/** 系统弹窗里不能撤销的操作用的颜色 */
export function dangerColor() {
  // 低版本基础库没有这个接口，按浅色处理
  const info = typeof uni.getAppBaseInfo === 'function' ? uni.getAppBaseInfo() as { theme?: string } : {}
  return info.theme === 'dark' ? DARK : LIGHT
}
