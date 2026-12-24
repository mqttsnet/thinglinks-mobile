import type { DictData } from './dict-item'
import type { CancelSignal } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'

/** 平台的数据字典。企业可以改自己的字典 */
export const createDictService = ({ request }: ServiceContext) => ({
  /** 一次取几种，按平台的顺序。没有这种字典时是空的 */
  async load(types: string[], signal?: CancelSignal): Promise<Record<string, DictData[]>> {
    const found = await request<Record<string, DictData[] | null>>('POST', '/oauth/anyUser/dict/findDictItemByType', { body: types, signal, retries: true })
    return Object.fromEntries(types.map(type => [type, found[type] ?? []]))
  },
})
