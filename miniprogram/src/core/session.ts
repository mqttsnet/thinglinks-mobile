import type { Session } from './api-client'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

const KEY = 'thinglinks.session'

let usable = () => true

/** 条件不满足时当作没有登录：页面显示未登录，也不会带着令牌发请求。本机保存的登录态不变，满足后自动恢复 */
export const limitSession = (check: () => boolean) => { usable = check }

export const useSession = defineStore('session', () => {
  const saved = ref<Session | undefined>(uni.getStorageSync(KEY) || undefined)
  const session = computed(() => usable() ? saved.value : undefined)

  function set(next: Session | undefined) {
    saved.value = next
    if (next) uni.setStorageSync(KEY, next)
    else uni.removeStorageSync(KEY)
  }

  return { session, set }
})
