import type { Permission } from '@/features/access/access'
import { t } from '@/core/i18n'
import { toast } from '@/ui/feedback'

/** 空间身份不够时的说明，其他情况没有 */
export function permissionHintOf(permission: Permission) {
  if (permission === 'needs-admin') return t('space.permission.needsAdmin')
  if (permission === 'needs-owner') return t('space.permission.needsOwner')
  return undefined
}

/** 有权限才执行；空间身份不够时只提示，不发请求 */
export function whenGranted(permission: Permission, run: () => void) {
  const hint = permissionHintOf(permission)
  if (permission === 'granted') run()
  else if (hint) toast(hint)
}
