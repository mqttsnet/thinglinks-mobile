import type { QueryClient } from '@tanstack/vue-query'
import { useQuery } from '@tanstack/vue-query'
import { computed } from 'vue'
import { thinglinks } from '@/client'
import { useSession } from '@/core/session'

export const ACCESS_KEY = 'access'

/** 当前企业的权限。切换企业后重新获取；接口返回没有权限时也会重新获取，见 main.ts。client 只在页面以外使用时传 */
export function useAccess(client?: QueryClient) {
  const store = useSession()
  const tenant = computed(() => store.session?.tenantId)
  const { data: access, isLoading, error, refetch } = useQuery({
    queryKey: [ACCESS_KEY, tenant],
    queryFn: ({ signal }) => thinglinks.access.load(signal),
    enabled: () => !!tenant.value,
  }, client)
  return { access, isLoading, error, refetch }
}
