import { useQueryClient } from '@tanstack/vue-query'
import { watch } from 'vue'
import { useSession } from '@/core/session'
import { usePendingTarget } from '@/features/open/pending-target'
import { navigate } from '@/navigation'
import { useLocalCache } from '@/platform/local-cache'

/**
 * 登录、退出、登录失效、切换企业都走这里，页面不用各自清缓存和跳转。
 * 必须同步执行：先清掉旧数据，再让查询换成新的键。
 * @returns 等回到首页的函数
 */
export function watchSessionChange() {
  const store = useSession()
  const pending = usePendingTarget()
  const cache = useLocalCache()
  const queryClient = useQueryClient()
  let settled = Promise.resolve()
  watch([() => !!store.session, () => store.session?.tenantId], () => {
    pending.onSession(store.session, store.isExpired())
    cache.onSession(store.session)
    queryClient.clear()
    // 跳转失败也要继续，否则暂存的目标一直打不开
    settled = navigate('home').catch(() => undefined)
  }, { flush: 'sync' })
  return () => settled
}
