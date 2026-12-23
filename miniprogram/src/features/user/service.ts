import type { ServiceContext } from '@/core/service'

export interface User { id: string, nickName?: string | null, mobile?: string | null, email?: string | null }

export const createUserService = ({ request }: ServiceContext) => ({
  me: () => request<User>('GET', '/oauth/anyone/getUserInfoById'),
})
