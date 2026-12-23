import type { SpaceRole } from './role'
import type { SpaceDetail } from './service'
import type { Access, Permission, SpaceAction } from '@/features/access/access'
import { t } from '@/core/i18n'
import { spaceRoleOf } from './role'

export type MemberActionType = 'set-admin' | 'unset-admin' | 'remove'
export interface MemberAction { type: MemberActionType, text: string, permission: Permission }
export interface MemberRow { id: string, name: string, role: SpaceRole, isMe: boolean, actions: MemberAction[] }

/** 成员和能对他做的操作。自己用“退出空间” */
export function memberRowsOf(space: SpaceDetail, access: Access, myId: string | undefined): MemberRow[] {
  const mine = spaceRoleOf(space.memberType)
  return space.members.map((member) => {
    const role = spaceRoleOf(member.memberType)
    const isMe = member.userId === myId
    const action = (type: MemberActionType, text: string, need: SpaceAction): MemberAction => ({ type, text, permission: access.checkMember(need, mine, role) })
    const actions = isMe
      ? []
      : [
          role === 'admin' ? action('unset-admin', t('space.member.unsetAdmin'), 'assign-admin') : action('set-admin', t('space.member.setAdmin'), 'assign-admin'),
          action('remove', t('space.member.remove'), 'manage-members'),
        ]
    return {
      id: member.userId,
      name: member.nickName || member.userId,
      role,
      isMe,
      actions: actions.filter(({ permission }) => permission !== 'hidden'),
    }
  })
}
