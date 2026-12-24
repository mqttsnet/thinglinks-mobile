import type { CancelSignal } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'

export interface User { id: string, nickName?: string | null, mobile?: string | null, email?: string | null }

export const createUserService = ({ request }: ServiceContext) => ({
  me: (signal?: CancelSignal) => request<User>('GET', '/oauth/anyone/getUserInfoById', { signal }),
})
