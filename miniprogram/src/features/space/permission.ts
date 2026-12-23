import type { Permission } from '@/features/access/access'
import { t } from '@/core/i18n'
import { toast } from '@/ui/feedback'

/** 有权限才执行；空间身份不够时只提示，不发请求 */
export function whenGranted(permission: Permission, run: () => void) {
  if (permission === 'granted') run()
  else if (permission === 'needs-admin') toast(t('space.permission.needsAdmin'))
  else if (permission === 'needs-owner') toast(t('space.permission.needsOwner'))
}
