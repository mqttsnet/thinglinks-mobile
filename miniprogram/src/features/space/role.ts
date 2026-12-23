/** 我在空间里的角色。服务端以后新增取值时落到 unknown，只能查看，不能管理。 */
export type SpaceRole = 'member' | 'admin' | 'owner' | 'unknown'

/**
 * 空间里能做的事。规则由 contracts/cases/space-access.json 约束，服务端会再判断一次。
 * - use-devices：查看、控制设备，处理告警
 * - manage-devices：绑定、解绑、改名、分配房间，修改空间资料
 * - manage-members：邀请和移除成员
 * - assign-admin：任命和撤销管理员
 * - leave：所有者要先转让才能退出，否则空间没有人管理
 */
export const SPACE_ACTIONS = ['use-devices', 'manage-devices', 'manage-members', 'assign-admin', 'transfer', 'delete', 'leave'] as const
export type SpaceAction = typeof SPACE_ACTIONS[number]

const ALLOWED: Record<SpaceRole, readonly SpaceAction[]> = {
  member: ['use-devices', 'leave'],
  admin: ['use-devices', 'manage-devices', 'manage-members', 'leave'],
  owner: ['use-devices', 'manage-devices', 'manage-members', 'assign-admin', 'transfer', 'delete'],
  unknown: [],
}

export const spaceRoleOf = (value: number | null | undefined): SpaceRole => (['member', 'admin', 'owner'] as const)[value ?? -1] ?? 'unknown'
export const canInSpace = (role: SpaceRole, action: SpaceAction) => ALLOWED[role].includes(action)
