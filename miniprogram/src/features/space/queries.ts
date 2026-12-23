import type { MaybeRefOrGetter } from 'vue'
import { useQuery } from '@tanstack/vue-query'
import { computed, toValue } from 'vue'
import { thinglinks } from '@/client'
import { useSession } from '@/core/session'

/** 查询键带上企业，切换企业后不会读到上一个企业的缓存 */
function useTenant() {
  const store = useSession()
  return computed(() => store.session?.tenantId)
}

export function useSpaces() {
  const tenant = useTenant()
  return useQuery({ queryKey: ['spaces', tenant], queryFn: () => thinglinks.spaces.mine(), enabled: () => !!tenant.value })
}

export function useSpace(id: MaybeRefOrGetter<string | undefined>) {
  const tenant = useTenant()
  return useQuery({ queryKey: ['space', tenant, () => toValue(id)], queryFn: () => thinglinks.spaces.detail(toValue(id)!), enabled: () => !!tenant.value && !!toValue(id) })
}
