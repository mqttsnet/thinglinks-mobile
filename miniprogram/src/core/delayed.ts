import { onScopeDispose, ref } from 'vue'

/** 过一会儿才变成 true。很快就加载好的不显示骨架屏，避免闪一下 */
export function useDelayed(delay: number) {
  const reached = ref(false)
  const timer = setTimeout(() => { reached.value = true }, delay)
  onScopeDispose(() => clearTimeout(timer))
  return reached
}
