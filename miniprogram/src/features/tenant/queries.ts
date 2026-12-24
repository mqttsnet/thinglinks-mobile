import type { MaybeRefOrGetter } from 'vue'
import { keepPreviousData, queryOptions, useMutation } from '@tanstack/vue-query'
import { toValue } from 'vue'
import { t } from '@/core/i18n'
import { useScopedQuery } from '@/scoped-query'
import { useThingLinks } from '@/thinglinks'
import { busy, toast } from '@/ui/feedback'
import { isAvailable } from './service'

const tenantKeys = { mine: ['tenant', 'mine'], joinable: ['tenant', 'joinable'] } as const

export const useTenants = () => useScopedQuery(({ thinglinks, user }) => queryOptions({
  queryKey: [...tenantKeys.mine, user],
  queryFn: ({ signal }) => thinglinks.tenants.mine(signal),
  enabled: user.signedIn,
}))

export const useJoinableTenants = (keyword: MaybeRefOrGetter<string>) => useScopedQuery(({ thinglinks, user }) => queryOptions({
  queryKey: [...tenantKeys.joinable, user, toValue(keyword)],
  queryFn: ({ signal }) => thinglinks.tenants.joinable(toValue(keyword), signal),
  enabled: user.signedIn,
  // 换关键词时先保留原来的列表，避免闪烁
  placeholderData: keepPreviousData,
}))

// 加入和切换成功后登录态改变，由 app/session-change.ts 统一清缓存、回首页

export function useJoinTenant() {
  const { tenants } = useThingLinks()
  return useMutation({ mutationFn: (id: string) => busy(tenants.join(id)) })
}

export function useEnterTenant() {
  const { tenants } = useThingLinks()
  return useMutation({ mutationFn: (id: string) => busy(tenants.enter(id)) })
}

/** 管理员可能已经把我加进企业：有可用的就进入第一家 */
export function useEnterFirstTenant() {
  const { tenants } = useThingLinks()
  return useMutation({
    async mutationFn() {
      const tenant = (await tenants.mine()).find(isAvailable)
      if (tenant) await tenants.enter(tenant.id)
      else toast(t('tenant.none.pending'))
    },
  })
}

export function useSetDefaultTenant() {
  const { tenants } = useThingLinks()
  return useMutation({ mutationFn: (id: string) => busy(tenants.setDefault(id)), meta: { refreshes: [tenantKeys.mine] } })
}
