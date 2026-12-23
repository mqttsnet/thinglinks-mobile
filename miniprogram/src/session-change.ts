import type { QueryClient } from '@tanstack/vue-query'
import type { Pinia } from 'pinia'
import { watch } from 'vue'
import { useSession } from '@/core/session'
import { openInvitationPreview } from '@/features/space/invitation-entry'
import { usePendingInvitation } from '@/features/space/pending-invitation'

/**
 * 登录、退出、登录失效、切换企业都走这里，页面不用各自清缓存和跳转。
 * 必须同步执行：先清掉旧数据，再让查询换成新的键。
 */
export function watchSessionChange(pinia: Pinia, queryClient: QueryClient) {
  const store = useSession(pinia)
  const pending = usePendingInvitation(pinia)
  return watch([() => !!store.session, () => store.session?.tenantId], () => {
    const invited = pending.keepFor(store.session?.tenantId)
    queryClient.clear()
    // 为了邀请才切换企业的，回到首页后接着打开它
    uni.switchTab({ url: '/pages/home/index', success: () => { if (invited) openInvitationPreview() } })
  }, { flush: 'sync' })
}
