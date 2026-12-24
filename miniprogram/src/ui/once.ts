import { ref, watch } from 'vue'

/** 内容第一次取到时执行，例如填进表单。只执行一次，后台刷新不能覆盖正在填写的内容。返回有没有执行过 */
export function useOnce<T>(source: () => T | undefined, run: (value: T) => void) {
  const done = ref(false)
  watch(source, (value) => {
    if (value === undefined || done.value) return
    run(value)
    done.value = true
  }, { immediate: true })
  return done
}
