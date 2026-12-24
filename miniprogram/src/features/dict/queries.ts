import type { DictData } from './dict-item'
import type { QueryScope } from '@/scoped-query'
import type { MaybeRefOrGetter } from 'vue'
import { queryOptions } from '@tanstack/vue-query'
import { toValue } from 'vue'
import { ApiError } from '@/core/api-error'
import { useLocalCache } from '@/platform/local-cache'
import { useScopedQuery } from '@/scoped-query'

const FRESH = 30 * 60_000

const isItems = (value: unknown): value is DictData[] => Array.isArray(value)

/** 对应共享逻辑的 DictRepository。每家企业的字典不一样，所以分开存 */
export const dictQuery = ({ thinglinks, user }: QueryScope, type: string, cache: ReturnType<typeof useLocalCache>) => queryOptions({
  queryKey: ['dict', type, user],
  async queryFn({ signal }) {
    const name = `dict/${type}`
    try {
      return await cache.refresh(name, async () => (await thinglinks.dicts.load([type], signal))[type]!)
    }
    catch (error) {
      // 取不到时用上次的
      const saved = error instanceof ApiError ? cache.read(name, isItems) : undefined
      if (!saved) throw error
      return saved
    }
  },
  enabled: !!user.tenantId,
  staleTime: FRESH,
  gcTime: FRESH,
})

/** 一种字典的全部项，按平台的顺序。没有这种字典时是空的。半小时内取过的不再请求，列表里很多行用同一种时只取一次 */
export function useDict(type: MaybeRefOrGetter<string>) {
  const cache = useLocalCache()
  return useScopedQuery(scope => dictQuery(scope, toValue(type), cache))
}
