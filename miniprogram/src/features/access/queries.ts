import { useQuery } from '@tanstack/vue-query'
import { computed } from 'vue'
import { thinglinks } from '@/client'
import { useSession } from '@/core/session'

export const ACCESS_KEY = 'access'

/** 当前企业的权限。切换企业后重新获取；接口返回没有权限时也会重新获取，见 main.ts */
export function useAccess() {
  const store = useSession()
  const tenant = computed(() => store.session?.tenantId)
  const { data: access, isLoading, error, refetch } = useQuery({
    queryKey: [ACCESS_KEY, tenant],
    queryFn: () => thinglinks.access.load(),
    enabled: () => !!tenant.value,
  })
  return { access, isLoading, error, refetch }
}
