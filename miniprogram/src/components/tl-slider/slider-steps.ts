export interface SliderRange { min: number, max: number, step: number }

/** 小数相加会有误差，按步长和最小值的小数位数取整 */
const decimalsOf = (value: number) => `${value}`.split('.')[1]?.length ?? 0

/** 从头到尾有几步。除不尽时最后一步短一些，保证能拖到最大值 */
export const stepCountOf = ({ min, max, step }: SliderRange) => step > 0 && max > min ? Math.ceil(Number(((max - min) / step).toFixed(6))) : 0

/** 第几步对应的值 */
export function valueAt(index: number, { min, max, step }: SliderRange) {
  const value = Math.min(max, Math.max(min, min + index * step))
  return Number(value.toFixed(Math.max(decimalsOf(min), decimalsOf(max), decimalsOf(step))))
}

/** 离这个值最近的是第几步，超出范围时取两端 */
export function indexOf(value: number, range: SliderRange) {
  const count = stepCountOf(range)
  if (value >= range.max) return count
  return Math.min(count, Math.max(0, Math.round((value - range.min) / range.step) || 0))
}
