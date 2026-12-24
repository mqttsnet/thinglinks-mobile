import type { Permission } from '@/features/access/access'
import { t } from '@/core/i18n'
import { toast } from '@/ui/feedback'

/** 空间身份不够时的说明，其他情况没有 */
export function permissionHintOf(permission: Permission) {
  if (permission === 'needs-admin') return t('space.permission.needsAdmin')
  if (permission === 'needs-owner') return t('space.permission.needsOwner')
  return undefined
}

/** 要有权限才能做的操作，对应安卓的 guarded。visible：显示入口；locked：空间身份不够的原因，点了只提示它，不发请求 */
export interface Guarded { visible: boolean, locked: string | undefined, press: () => void }

export function guarded(permission: Permission, run: () => void): Guarded {
  const hint = permissionHintOf(permission)
  return { visible: permission !== 'hidden', locked: hint, press: () => hint ? toast(hint) : permission === 'granted' && run() }
}
