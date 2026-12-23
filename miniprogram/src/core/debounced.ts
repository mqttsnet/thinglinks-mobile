import type { Ref } from 'vue'
import { onUnmounted, ref, watch } from 'vue'

/** 停止输入一会儿后才更新，用来搜索 */
export function useDebounced(input: Ref<string>, delay = 300) {
  const settled = ref(input.value.trim())
  let timer: ReturnType<typeof setTimeout> | undefined
  watch(input, (value) => {
    clearTimeout(timer)
    timer = setTimeout(() => { settled.value = value.trim() }, delay)
  })
  onUnmounted(() => clearTimeout(timer))
  return settled
}
