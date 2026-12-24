import type { CacheStore } from '@/core/local-cache'
import { log } from '@/core/log'

/** 登录态、同意记录、首页空间也在本机存储里，靠前缀分开 */
const PREFIX = 'thinglinks.cache/'

/** 支付宝单条最多这么长，是三家里最小的 */
const MAX_LENGTH = 200 * 1024

function safely<T>(action: string, run: () => T): T | undefined {
  try {
    return run()
  }
  catch (error) {
    log.info('cache', `${action}缓存失败`, error)
    return undefined
  }
}

export const cacheStore: CacheStore = {
  read: key => safely('读取', () => (uni.getStorageSync(PREFIX + key) as string | null) || undefined),

  write(key, value) {
    // 太大时连旧的也删掉，否则会一直读到过时的内容
    const isTooLong = value !== undefined && value.length > MAX_LENGTH
    safely('写入', () => value === undefined || isTooLong ? uni.removeStorageSync(PREFIX + key) : uni.setStorageSync(PREFIX + key, value))
  },

  clear() {
    safely('清除', () => uni.getStorageInfoSync().keys.filter(key => key.startsWith(PREFIX)).forEach(key => uni.removeStorageSync(key)))
  },
}
