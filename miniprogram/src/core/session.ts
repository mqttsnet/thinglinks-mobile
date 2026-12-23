import type { Session } from './api-client'
import { defineStore } from 'pinia'
import { ref } from 'vue'

const KEY = 'thinglinks.session'

export const useSession = defineStore('session', () => {
  const session = ref<Session | undefined>(uni.getStorageSync(KEY) || undefined)

  function set(next: Session | undefined) {
    session.value = next
    if (next) uni.setStorageSync(KEY, next)
    else uni.removeStorageSync(KEY)
  }

  return { session, set }
})
