import type { SpaceInvitationCode } from './invitation-code'
import { thinglinks } from '@/client'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { permissions } from '@/platform/permission'
import { scanQrCode } from '@/platform/scan'
import { busy, confirm, notice, toast, toastError } from '@/ui/feedback'
import { parseInvitationCode } from './invitation-code'
import { usePendingInvitation } from './pending-invitation'

export const openInvitationPreview = () => { uni.navigateTo({ url: '/pages-space/preview/index' }) }
const openManualEntry = () => { uni.navigateTo({ url: '/pages-space/join/index' }) }

/** 扫到或者输入邀请以后，进到能预览的那一步 */
export function useInvitationEntry() {
  const store = useSession()
  const pending = usePendingInvitation()

  /** 返回 false 表示不用继续：企业停用，或者用户取消 */
  async function enterTenant(tenantId: string) {
    const { step, name = t('space.join.otherTenant') } = await busy(thinglinks.tenants.entryTo(tenantId))
    if (step === 'disabled') {
      await notice(t('space.join.disabled', name))
      return false
    }
    if (step === 'none') {
      openInvitationPreview()
      return true
    }
    const joins = step === 'join'
    if (!await confirm(t(joins ? 'space.join.joinTenant' : 'space.join.switch', name), t(joins ? 'tenant.join.action' : 'tenant.switch'))) return false
    // 登录态一变，main.ts 会回首页并打开预览
    await busy(joins ? thinglinks.tenants.join(tenantId) : thinglinks.tenants.enter(tenantId))
    return true
  }

  async function open(code: SpaceInvitationCode) {
    pending.set(code)
    try {
      if (!await enterTenant(code.tenantId)) pending.clear()
    }
    catch (error) {
      pending.clear()
      toastError(error)
    }
  }

  /** 二维码的内容按扫码处理，其他内容当作当前企业的邀请码 */
  function enter(text: string) {
    const code = parseInvitationCode(text)
    if (code) return open(code)
    const tenantId = store.session?.tenantId
    if (!tenantId) return
    pending.set({ tenantId, token: text.trim() })
    openInvitationPreview()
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
      const code = parseInvitationCode(result.text)
      if (code) return open(code)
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
