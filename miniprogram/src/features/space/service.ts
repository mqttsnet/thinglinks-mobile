import type { CancelSignal } from '@/core/abort'
import type { ApiClient } from '@/core/api-client'
import type { ServiceContext } from '@/core/service'
import { createPager } from '@/core/pager'

export interface SpaceSummary { id: string, spaceName: string, fullName?: string | null, memberType?: number, memberCount: number, deviceCount: number }
export interface SpaceMember { userId: string, nickName?: string | null, memberType?: number }
export interface SpaceRoom { id: string, roomName: string }
interface Device { deviceIdentification: string, deviceName?: string | null, productName?: string | null, /** 1 是网关 */ nodeType?: number | null, connectStatus?: number | null }
export interface SpaceDevice extends Device {
  /** 设备在这个空间里的名称，没有设置时为空 */
  deviceAlias?: string | null
  /** 为空表示没有分配房间 */
  roomId?: string | null
  /** 子设备随网关进入空间，不能单独解绑 */
  followsGateway?: boolean
  gatewayIdentification?: string | null
}
/** 企业名下还没有放进空间的设备 */
export type BindableDevice = Device
export interface SpaceDetail { id: string, spaceName: string, fullName?: string | null, remark?: string | null, memberType?: number, members: SpaceMember[], /** 按显示顺序排列 */ rooms: SpaceRoom[], /** 包括跟随网关进入空间的子设备 */ devices: SpaceDevice[] }
/** 刚生成的空间邀请。token 只能使用一次，也只在这时返回；expireTime 是服务端时间，格式 yyyy-MM-dd HH:mm:ss */
export interface SpaceInvitation { id: string, scene: string, tenantId: string, token: string, expireTime: string }
/** 还能使用的邀请，用来查看和撤销。memberType 是加入后的角色 */
export interface SpaceInvitationRecord { id: string, memberType?: number, inviterNickName?: string | null, createdTime?: string | null, expireTime: string }
/** 接受邀请前给用户确认的内容 */
export interface SpaceInvitationPreview { spaceName: string, inviterNickName?: string | null, memberType?: number, expireTime: string }

/** 界面上显示的设备名称 */
export const deviceNameOf = (device: Device & Pick<SpaceDevice, 'deviceAlias'>) =>
  [device.deviceAlias, device.deviceName].find(name => name?.trim()) ?? device.deviceIdentification
export const isGateway = (device: Device) => device.nodeType === 1

/** 常用设备最多几个 */
export const MAX_FAVORITES = 20
const PAGE_SIZE = 20

const ROOT = '/mobile/space'
/** 设备标识由设备厂商决定，可能带有特殊字符 */
const devicePath = (id: string, device: string) => `${ROOT}/${id}/devices/${encodeURIComponent(device)}`
const form = (name: string, address?: string | null, remark?: string | null) => ({
  spaceName: name.trim(),
  ...(address?.trim() && { fullName: address.trim() }),
  ...(remark?.trim() && { remark: remark.trim() }),
})

async function bindableDevices(request: ApiClient, id: string, keyword: string | null | undefined, page: number, signal?: CancelSignal) {
  // 服务端的长整数用字符串返回
  const { records, total } = await request<{ records?: BindableDevice[] | null, total: string | number }>('GET', `${ROOT}/${id}/bindable-devices`, {
    query: { keyword: keyword?.trim() || undefined, current: `${page}`, size: `${PAGE_SIZE}` },
    signal,
  })
  return { devices: records ?? [], hasMore: page * PAGE_SIZE < Number(total) }
}

export type SpaceService = ReturnType<typeof createSpaceService>

export const createSpaceService = ({ request }: ServiceContext) => ({
  mine: (signal?: CancelSignal) => request<SpaceSummary[]>('GET', ROOT, { signal }),
  detail: (id: string, signal?: CancelSignal) => request<SpaceDetail>('GET', `${ROOT}/${id}`, { signal }),
  /** 返回新空间的编号 */
  create: (name: string, address?: string | null, remark?: string | null) => request<string>('POST', ROOT, { body: form(name, address, remark) }),
  update: (id: string, name: string, address?: string | null, remark?: string | null) => request<unknown>('PUT', `${ROOT}/${id}`, { body: form(name, address, remark) }),
  delete: (id: string) => request<unknown>('DELETE', `${ROOT}/${id}`),
  leave: (id: string) => request<unknown>('POST', `${ROOT}/${id}/leave`),
  setAdmin: (id: string, userId: string, admin: boolean) => request<unknown>('PUT', `${ROOT}/${id}/members/${userId}`, { body: { memberType: admin ? 1 : 0 } }),
  removeMember: (id: string, userId: string) => request<unknown>('DELETE', `${ROOT}/${id}/members/${userId}`),
  /** 转让后自己变为管理员 */
  transfer: (id: string, userId: string) => request<unknown>('POST', `${ROOT}/${id}/transfer`, { body: { userId } }),

  /** 返回新房间的编号 */
  createRoom: (id: string, name: string) => request<string>('POST', `${ROOT}/${id}/rooms`, { body: { roomName: name.trim() } }),
  renameRoom: (id: string, roomId: string, name: string) => request<unknown>('PUT', `${ROOT}/${id}/rooms/${roomId}`, { body: { roomName: name.trim() } }),
  /** index：移到第几个，从 0 开始，其他房间依次顺延 */
  moveRoom: (id: string, roomId: string, index: number) => request<unknown>('PUT', `${ROOT}/${id}/rooms/${roomId}`, { body: { sortValue: index } }),
  /** 里面的设备变为没有分配房间 */
  deleteRoom: (id: string, roomId: string) => request<unknown>('DELETE', `${ROOT}/${id}/rooms/${roomId}`),

  /** 企业名下还没有放进空间的设备，只包括我在企业里有权管理的。keyword 匹配设备标识的一部分，或完整的设备名称；page 从 1 开始 */
  bindableDevices: (id: string, keyword?: string | null, page = 1) => bindableDevices(request, id, keyword, page),
  /** 分页加载 bindableDevices。绑定成功后调用 markGone，这一项留在界面上，也不会漏掉后面的 */
  bindablePager: (id: string, keyword?: string | null) => createPager<BindableDevice>({
    pageSize: PAGE_SIZE,
    keyOf: device => device.deviceIdentification,
    async fetch(page, signal) {
      const { devices, hasMore } = await bindableDevices(request, id, keyword, page, signal)
      return { items: devices, hasMore }
    },
  }),
  bindDevice: (id: string, device: string) => request<unknown>('POST', `${ROOT}/${id}/devices`, { body: { deviceIdentification: device } }),
  /** 解绑网关时，它的子设备一起离开空间 */
  unbindDevice: (id: string, device: string) => request<unknown>('DELETE', devicePath(id, device)),
  /** 名称和房间都以这次提交的为准，没有改的那项也要传。名称为空时恢复显示设备原来的名称，房间为空表示不分配 */
  updateDevice: (id: string, device: string, alias?: string | null, roomId?: string | null) =>
    request<unknown>('PUT', devicePath(id, device), { body: { deviceAlias: alias?.trim() ?? '', roomId: roomId ?? null } }),
  /** 网关的子设备 */
  childDevices: (id: string, gateway: string, signal?: CancelSignal) => request<SpaceDevice[]>('GET', `${devicePath(id, gateway)}/children`, { signal }),

  /** 我在这个空间的常用设备，按我排的顺序 */
  favorites: (id: string, signal?: CancelSignal) => request<SpaceDevice[]>('GET', `${ROOT}/${id}/favorites`, { signal }),
  /** devices：设备标识，按显示顺序整体保存，最多 MAX_FAVORITES 个 */
  saveFavorites: (id: string, devices: string[]) => request<unknown>('PUT', `${ROOT}/${id}/favorites`, { body: { deviceIdentifications: devices } }),

  /** minutes：有效期，5 分钟到 24 小时 */
  invite: (id: string, admin: boolean, minutes: number) => request<SpaceInvitation>('POST', `${ROOT}/${id}/invitations`, { body: { memberType: admin ? 1 : 0, expireMinutes: minutes } }),
  /** 还能使用的邀请 */
  invitations: (id: string, signal?: CancelSignal) => request<SpaceInvitationRecord[]>('GET', `${ROOT}/${id}/invitations`, { signal }),
  revokeInvitation: (id: string, invitationId: string) => request<unknown>('DELETE', `${ROOT}/${id}/invitations/${invitationId}`),
  /** 查看当前企业里的空间邀请，不会加入。邀请属于其他企业时，要先加入并切换到那家企业 */
  previewInvitation: (token: string, signal?: CancelSignal) => request<SpaceInvitationPreview>('GET', '/mobile/anyone/spaceInvitation', { query: { token: token.trim() }, signal }),
  /** 接受当前企业里的空间邀请，返回空间编号 */
  acceptInvitation: async (token: string) =>
    (await request<{ spaceId: string }>('POST', '/mobile/anyone/spaceInvitation/accept', { body: { token: token.trim() } })).spaceId,
})
