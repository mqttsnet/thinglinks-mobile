import { onScopeDispose, ref, watch } from 'vue'

/** 拉下超过这么多，或者快速往下划时关闭，单位是像素和像素每毫秒 */
const FAR = 120
const FAST = 0.5

export const shouldClose = (distance: number, duration: number) => distance > FAR || (distance > 20 && distance / Math.max(duration, 1) > FAST)

/** 关闭动画播完才移除内容。mounted 决定画不画，shown 决定在屏幕里还是外面 */
export function usePresence(open: () => boolean, duration: number) {
  const mounted = ref(false)
  const shown = ref(false)
  let timer: ReturnType<typeof setTimeout> | undefined
  watch(open, (isOpen) => {
    clearTimeout(timer)
    if (isOpen) mounted.value = true
    else shown.value = false
    // 刚画出来时先在屏幕外面，下一帧再移进来，才有动画
    timer = setTimeout(() => {
      if (isOpen) shown.value = true
      else mounted.value = false
    }, isOpen ? 30 : duration)
  }, { immediate: true })
  onScopeDispose(() => clearTimeout(timer))
  return { mounted, shown }
}
