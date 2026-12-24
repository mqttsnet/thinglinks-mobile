import type { QueryScope } from '@/scoped-query'
import { queryOptions } from '@tanstack/vue-query'
import { useScopedQuery } from '@/scoped-query'

export const accessKey = ['access'] as const

export const accessQuery = ({ thinglinks, user }: QueryScope) => queryOptions({
  queryKey: [...accessKey, user],
  queryFn: ({ signal }) => thinglinks.access.load(signal),
  enabled: !!user.tenantId,
})

/** 当前企业的权限。接口返回没有权限时会重新获取，见 app/install.ts */
export const useAccess = () => useScopedQuery(accessQuery)
