import type { MaybeRefOrGetter } from 'vue'
import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/vue-query'
import { toValue } from 'vue'
import { thinglinks } from '@/client'
import { t } from '@/core/i18n'
import { useQueryScope } from '@/core/query-scope'
import { busy, toast } from '@/ui/feedback'
import { isAvailable } from './service'

const TENANTS = 'tenants'

export function useTenants() {
  const scope = useQueryScope()
  return useQuery({ queryKey: [TENANTS, scope], queryFn: ({ signal }) => thinglinks.tenants.mine(signal), enabled: () => scope.value.signedIn })
}

export function useJoinableTenants(keyword: MaybeRefOrGetter<string>) {
  const scope = useQueryScope()
  return useQuery({
    queryKey: ['joinable-tenants', scope, () => toValue(keyword)],
    queryFn: ({ signal }) => thinglinks.tenants.joinable(toValue(keyword), signal),
    enabled: () => scope.value.signedIn,
    // 换关键词时先保留原来的列表，避免闪烁
    placeholderData: keepPreviousData,
  })
}

// 加入和切换成功后登录态改变，由 main.ts 统一清缓存、回首页

export const useJoinTenant = () => useMutation({ mutationFn: (id: string) => busy(thinglinks.tenants.join(id)) })
export const useEnterTenant = () => useMutation({ mutationFn: (id: string) => busy(thinglinks.tenants.enter(id)) })

/** 管理员可能已经把我加进企业：有可用的就进入第一家 */
export const useEnterFirstTenant = () => useMutation({
  mutationFn: async () => {
    const tenant = (await thinglinks.tenants.mine()).find(isAvailable)
    if (tenant) await thinglinks.tenants.enter(tenant.id)
    else toast(t('tenant.none.pending'))
  },
})

export function useSetDefaultTenant() {
  const client = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => busy(thinglinks.tenants.setDefault(id)),
    onSuccess: () => client.invalidateQueries({ queryKey: [TENANTS] }),
  })
}
