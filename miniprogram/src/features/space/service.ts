import type { ServiceContext } from '@/core/service'

export interface SpaceSummary { id: string, spaceName: string, fullName?: string | null, memberType?: number, memberCount: number, deviceCount: number }
export interface SpaceMember { userId: string, nickName?: string | null, memberType?: number }
export interface SpaceDevice { deviceIdentification: string, deviceName?: string | null, productName?: string | null, connectStatus?: number }
export interface SpaceDetail { id: string, spaceName: string, fullName?: string | null, remark?: string | null, memberType?: number, members: SpaceMember[], devices: SpaceDevice[] }
/** token 只能使用一次，expireTime 是服务端时间，格式 yyyy-MM-dd HH:mm:ss */
export interface SpaceInvitation { scene: string, token: string, expireTime: string }

const ROOT = '/mobile/space'
const form = (name: string, address?: string | null, remark?: string | null) => ({
  spaceName: name.trim(),
  ...(address?.trim() && { fullName: address.trim() }),
  ...(remark?.trim() && { remark: remark.trim() }),
})

export const createSpaceService = ({ request }: ServiceContext) => ({
  mine: () => request<SpaceSummary[]>('GET', ROOT),
  detail: (id: string) => request<SpaceDetail>('GET', `${ROOT}/${id}`),
  /** 返回新空间的编号 */
  create: (name: string, address?: string | null, remark?: string | null) => request<string>('POST', ROOT, { body: form(name, address, remark) }),
  update: (id: string, name: string, address?: string | null, remark?: string | null) => request<unknown>('PUT', `${ROOT}/${id}`, { body: form(name, address, remark) }),
  delete: (id: string) => request<unknown>('DELETE', `${ROOT}/${id}`),
  leave: (id: string) => request<unknown>('POST', `${ROOT}/${id}/leave`),
  setAdmin: (id: string, userId: string, admin: boolean) => request<unknown>('PUT', `${ROOT}/${id}/members/${userId}`, { body: { memberType: admin ? 1 : 0 } }),
  removeMember: (id: string, userId: string) => request<unknown>('DELETE', `${ROOT}/${id}/members/${userId}`),
  /** minutes：有效期，5 分钟到 24 小时 */
  invite: (id: string, admin: boolean, minutes: number) => request<SpaceInvitation>('POST', `${ROOT}/${id}/invitations`, { body: { memberType: admin ? 1 : 0, expireMinutes: minutes } }),
  /** 接受当前企业里的空间邀请，返回空间编号。邀请属于其他企业时，要先加入并切换到那家企业 */
  acceptInvitation: async (token: string) =>
    (await request<{ spaceId: string }>('POST', '/mobile/anyone/spaceInvitation/accept', { body: { token: token.trim() } })).spaceId,
})
