import type { Access } from './access'
import type { ServiceContext } from '@/core/service'
import { createAccess } from './access'

export const createAccessService = ({ request }: ServiceContext) => ({
  load: async (): Promise<Access> => createAccess((await request<{ resources: string[] }>('GET', '/mobile/anyone/bootstrap')).resources),
})
