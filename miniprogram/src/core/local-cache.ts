import type { Session } from './api-client'
import { log } from './log'

/** 缓存写到哪里，由平台实现。读写失败当作没有缓存，不能抛错 */
export interface CacheStore {
  read: (key: string) => string | undefined
  /** 传入 undefined 表示删除 */
  write: (key: string, value: string | undefined) => void
  /** 只清缓存，不能动登录态、同意记录等其他内容 */
  clear: () => void
}

/**
 * 断网时还能看到上次的内容，对应共享逻辑的 LocalCache。
 * 每家企业分开存；退出登录、登录失效时全部清掉，所以不会留给下一个登录的人。没有登录或者没有企业时不读也不写。
 */
export function createLocalCache(store: CacheStore, session: Session | undefined) {
  let tenantId = session?.tenantId
  // 上次退出时可能没来得及清完
  if (!session) store.clear()

  const keyOf = (name: string) => tenantId && `${tenantId}/${name}`

  function write(name: string, value: unknown) {
    const key = keyOf(name)
    if (key) store.write(key, JSON.stringify(value))
  }

  return {
    /** 登录态变化后调用 */
    onSession(next: Session | undefined) {
      if (!next) store.clear()
      tenantId = next?.tenantId
    },

    /** @param isValid 检查内容还能不能用，升级后格式可能变了，不能用的会丢掉 */
    read<T>(name: string, isValid: (value: unknown) => value is T): T | undefined {
      const key = keyOf(name)
      const text = key && store.read(key)
      if (!key || !text) return undefined
      try {
        const value: unknown = JSON.parse(text)
        if (isValid(value)) return value
      }
      catch {
        // 和格式不对一样处理
      }
      log.info('cache', `丢弃看不懂的缓存：${name}`)
      store.write(key, undefined)
      return undefined
    },

    write,

    /** 取最新的，成功后存起来。等待时切换了企业就不存，避免存到别的企业 */
    async refresh<T>(name: string, fetch: () => Promise<T>): Promise<T> {
      const before = tenantId
      const value = await fetch()
      if (tenantId === before) write(name, value)
      return value
    },
  }
}
