import type { Language } from '@/core/language'
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { language } from '@/core/i18n'
import { LANGUAGES, resolveLanguage } from '@/core/language'
import { appInfo } from './app-info'

const KEY = 'thinglinks.language'

/** 用户选的语言，没有选过时跟随系统。只存在本机，退出登录不清除 */
export const useLanguage = defineStore('language', () => {
  const saved = uni.getStorageSync(KEY) as string
  const chosen = ref(LANGUAGES.find(item => item === saved))

  function choose(next: Language | undefined) {
    chosen.value = next
    if (next) uni.setStorageSync(KEY, next)
    else uni.removeStorageSync(KEY)
    apply()
  }

  function apply() {
    language.value = resolveLanguage(chosen.value, [appInfo().language ?? ''])
  }

  apply()
  return { chosen, choose }
})
