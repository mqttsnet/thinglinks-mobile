import type { QueryClient } from '@tanstack/vue-query'
import type { Pinia } from 'pinia'
import { watch } from 'vue'
import { useSession } from '@/core/session'
import { usePendingTarget } from '@/features/open/pending-target'
import { useLocalCache } from '@/local-cache'

/**
 * 登录、退出、登录失效、切换企业都走这里，页面不用各自清缓存和跳转。
 * 必须同步执行：先清掉旧数据，再让查询换成新的键。
 * @returns 等回到首页的函数
 */
export function watchSessionChange(pinia: Pinia, queryClient: QueryClient) {
  const store = useSession(pinia)
  const pending = usePendingTarget(pinia)
  const cache = useLocalCache(pinia)
  let settled = Promise.resolve()
  watch([() => !!store.session, () => store.session?.tenantId], () => {
    pending.onSession(store.session, store.isExpired())
    cache.onSession(store.session)
    queryClient.clear()
    settled = new Promise(resolve => uni.switchTab({ url: '/pages/home/index', complete: () => resolve() }))
  }, { flush: 'sync' })
  return () => settled
}
