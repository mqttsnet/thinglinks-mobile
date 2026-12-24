import type { Session } from './api-client'
import { defineStore } from 'pinia'
import { computed, ref, shallowRef } from 'vue'

const KEY = 'thinglinks.session'

export const useSession = defineStore('session', () => {
  const saved = ref<Session | undefined>(uni.getStorageSync(KEY) || undefined)
  const usable = shallowRef<() => boolean>(() => true)
  const session = computed(() => usable.value() ? saved.value : undefined)

  /** 条件不满足时当作没有登录：页面显示未登录，也不会带着令牌发请求。本机保存的登录态不变，满足后自动恢复 */
  const limit = (check: () => boolean) => { usable.value = check }

  /** 上一次退出是因为登录失效，而不是用户自己退出 */
  let expired = false

  function set(next: Session | undefined, byExpiry = false) {
    // 先改原因再通知，收到变化时就能读到
    expired = byExpiry
    saved.value = next
    if (next) uni.setStorageSync(KEY, next)
    else uni.removeStorageSync(KEY)
  }

  return { session, limit, set, isExpired: () => expired }
})
