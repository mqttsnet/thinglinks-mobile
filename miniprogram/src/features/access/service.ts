import type { Access } from './access'
import type { CancelSignal } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'
import { createAccess } from './access'

export const createAccessService = ({ request }: ServiceContext) => ({
  load: async (signal?: CancelSignal): Promise<Access> => createAccess((await request<{ resources: string[] }>('GET', '/mobile/anyone/bootstrap', { signal })).resources),
})
