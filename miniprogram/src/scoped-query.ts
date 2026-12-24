import type { ThingLinks } from '@/thinglinks'
import type { QueryKey, UndefinedInitialQueryOptionsWithDataTag, UseQueryOptions } from '@tanstack/vue-query'
import { useQuery } from '@tanstack/vue-query'
import { computed } from 'vue'
import { useSession } from '@/core/session'
import { useThingLinks } from '@/thinglinks'

/** 查询键都要带上 user：登录态或企业变了，键就跟着变。app/session-change.ts 同时清空缓存，不会读到上一个用户或企业的数据 */
export interface QueryScope { thinglinks: ThingLinks, user: { signedIn: boolean, tenantId?: string } }

export function useQueryScope() {
  const thinglinks = useThingLinks()
  const store = useSession()
  return computed((): QueryScope => ({ thinglinks, user: { signedIn: !!store.session, tenantId: store.session?.tenantId } }))
}

export interface ScopedQueryOptions {
  /** 另外还要满足的条件 */
  enabled?: () => boolean
  /** 页面一直留在后台，例如首页。取不到内容时不能打断正在看的页面 */
  background?: boolean
}

/** 登录态、企业或参数变了就换成新的查询 */
export function useScopedQuery<Data, Key extends QueryKey>(query: (scope: QueryScope) => UndefinedInitialQueryOptionsWithDataTag<Data, Error, Data, Key>, { enabled = () => true, background = false }: ScopedQueryOptions = {}) {
  const scope = useQueryScope()
  return useQuery<Data, Error, Data, Key>(() => {
    const options = query(scope.value)
    // 库的类型允许每一项都是 ref，和泛型的 Data 对不上，这里都是普通的值
    return { ...options, enabled: options.enabled !== false && enabled(), meta: { background } } as UseQueryOptions<Data, Error, Data, Data, Key>
  })
}

declare module '@tanstack/vue-query' {
  interface Register {
    queryMeta: { background?: boolean }
    mutationMeta: {
      /** 成功后要刷新的查询，按前缀匹配 */
      refreshes?: readonly QueryKey[]
      /** 等刷新完才算完成，这样界面可以一直显示新内容，不会跳回去再跳过来 */
      awaitsRefresh?: boolean
      /** 页面自己说明失败的原因，不用统一提示 */
      silent?: boolean
    }
  }
}
