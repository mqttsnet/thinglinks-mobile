import type { CancelSignal } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'

/** 平台的系统参数。只能取到标记为“前端可见”的 */
export const createParameterService = ({ request }: ServiceContext) => ({
  /** 没有配置或者不可见的，结果里没有 */
  load: (keys: string[], signal?: CancelSignal) =>
    request<Record<string, string>>('POST', '/oauth/anyone/parameter/findParamMapByKey', { body: keys, signal, retries: true }),
})
