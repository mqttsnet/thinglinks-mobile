import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { parseOpenTarget } from '@/features/open/open-target'
import { usePendingTarget } from '@/features/open/pending-target'
import { permissions } from '@/platform/permission'
import { scanQrCode } from '@/platform/scan'
import { confirm, toast } from '@/ui/feedback'
import { openInvitationPreview } from './invitation-preview'

const openManualEntry = () => { uni.navigateTo({ url: '/pages-space/join/index' }) }

/** 扫码，或者手动输入邀请码。识别出来后交给 open-coordinator 处理 */
export function useInvitationEntry() {
  const store = useSession()
  const pending = usePendingTarget()

  /** 二维码的内容按扫码处理，其他内容当作当前企业的邀请码 */
  function enter(text: string) {
    const target = parseOpenTarget(text)
    if (target) return pending.offer(target)
    const tenantId = store.session?.tenantId
    if (tenantId) openInvitationPreview({ tenantId, token: text.trim() })
  }

  /** 手动输入的邀请码只能用在当前企业，还没有企业时不提供 */
  const canEnterManually = () => !!store.session?.tenantId

  async function explainDenied(failure: 'denied' | 'system-denied') {
    const manual = canEnterManually()
    const { confirm: settings, cancel } = await uni.showModal({
      title: t('scan.denied.title'),
      content: t(manual ? 'scan.denied.message' : 'scan.denied.message.noTenant'),
      confirmText: t('common.settings'),
      cancelText: manual ? t('scan.manual') : t('common.cancel'),
    })
    if (settings) permissions.openSettings('camera', failure === 'system-denied')
    else if (cancel && manual) openManualEntry()
  }

  async function scan(): Promise<void> {
    const result = await scanQrCode()
    if ('text' in result) {
      const target = parseOpenTarget(result.text)
      if (target) return pending.offer(target)
      if (await confirm(t('scan.invalid'), t('scan.again'))) return scan()
      return
    }
    if (result.failure === 'denied' || result.failure === 'system-denied') return explainDenied(result.failure)
    if (result.failure !== 'unsupported') return
    if (!canEnterManually()) return void toast(t('scan.unsupported.noTenant'))
    openManualEntry()
    toast(t('scan.unsupported'))
  }

  return { scan, enter }
}
