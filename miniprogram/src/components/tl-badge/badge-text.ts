/** 0 不显示，超过 99 显示“99+” */
export function badgeTextOf(count: number) {
  if (!(count > 0)) return ''
  return count > 99 ? '99+' : `${Math.floor(count)}`
}
