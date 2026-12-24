import type { Menus } from '@/features/menu/menus'
import type { SpaceRole } from '@/features/space/role'
import { AppResource } from '@/core/generated/app-resources'

/**
 * - hidden：不显示入口
 * - needs-admin、needs-owner：保留入口，点了提示“需要空间管理员 / 所有者”
 */
export type Permission = 'granted' | 'hidden' | 'needs-admin' | 'needs-owner'

/** 空间里能做的事：要有的资源权限，和要有的空间角色 */
const ACTIONS = {
  'control-device': [AppResource.deviceControl, 'member'],
  'edit': [AppResource.spaceEdit, 'admin'],
  'claim-device': [AppResource.spaceClaim, 'admin'],
  'bind-device': [AppResource.spaceBind, 'admin'],
  'unbind-device': [AppResource.spaceUnbind, 'admin'],
  'manage-members': [AppResource.spaceMember, 'admin'],
  'assign-admin': [AppResource.spaceMember, 'owner'],
  'transfer': [AppResource.spaceEdit, 'owner'],
  'delete': [AppResource.spaceEdit, 'owner'],
  // 所有者要先转让才能退出，否则空间没有人管理
  'leave': [AppResource.space, 'member'],
  'handle-alarm': [AppResource.alarmHandle, 'member'],
} as const satisfies Record<string, readonly [AppResource, SpaceRole]>

export type SpaceAction = keyof typeof ACTIONS
export const SPACE_ACTIONS = Object.keys(ACTIONS) as SpaceAction[]

const LEVEL: Record<SpaceRole, number> = { unknown: 0, member: 1, admin: 2, owner: 3 }

export interface Access {
  /** 企业没有给他开通任何 App 功能 */
  isEmpty: boolean
  /** 平台配置的菜单，已经去掉没有权限的 */
  menus: Menus
  /** 菜单里有没有首页。没有时，和首页有关的内容都不显示 */
  hasHome: boolean
  has: (resource: AppResource) => boolean
  check: (action: SpaceAction, role: SpaceRole) => Permission
  /** 能不能对某个成员做这件事：只能操作身份比自己低的成员，所有者要先转让。规则由 contracts/cases/member-access.json 约束 */
  checkMember: (action: SpaceAction, role: SpaceRole, target: SpaceRole) => Permission
}

/** 当前用户在当前企业的权限。这里只决定界面怎么显示，服务端会再检查一次。规则由 contracts/cases/space-access.json 约束。 */
export function createAccess(codes: readonly string[], menus: Menus = { tabs: [], entries: [] }): Access {
  const has = (resource: AppResource) => codes.includes(resource)
  const check: Access['check'] = (action, role) => {
    const [resource, minimum] = ACTIONS[action]
    if (!has(resource) || (action === 'leave' && role === 'owner')) return 'hidden'
    if (LEVEL[role] >= LEVEL[minimum]) return 'granted'
    return minimum === 'owner' ? 'needs-owner' : minimum === 'admin' ? 'needs-admin' : 'hidden'
  }
  return {
    isEmpty: codes.length === 0,
    menus,
    hasHome: menus.tabs.some(({ resource }) => resource === AppResource.home),
    has,
    check,
    checkMember(action, role, target) {
      if (target === 'owner') return 'hidden'
      const permission = check(action, role)
      return permission === 'granted' && LEVEL[target] >= LEVEL[role] ? 'needs-owner' : permission
    },
  }
}
