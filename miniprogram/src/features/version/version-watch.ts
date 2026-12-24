import type { createVersionChecker, Update } from './version-checker'
import { shallowRef } from 'vue'

const INTERVAL = 6 * 60 * 60_000

/** 什么时候检查、什么时候提醒。启动时检查一次，回到前台且距离上次超过 6 小时再查 */
export function createVersionWatch(checker: ReturnType<typeof createVersionChecker>, open: (update: Update) => void) {
  /** 正在提醒的更新 */
  const current = shallowRef<Update>()
  let checkedAt: number | undefined

  return {
    current,

    async onForeground(now = Date.now()) {
      // 必须更新的，用户离开后再回来也要接着显示
      if (current.value?.advice === 'required') return open(current.value)
      if (checkedAt !== undefined && now - checkedAt < INTERVAL) return
      checkedAt = now
      const update = await checker.check()
      if (!update) return
      current.value = update
      open(update)
    },

    /** 以后再说。下次检查到时还会提醒 */
    later: () => { current.value = undefined },

    skip() {
      if (current.value) checker.skip(current.value)
      current.value = undefined
    },
  }
}
