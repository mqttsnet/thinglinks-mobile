import type { OpenTarget } from '@/features/open/open-target'
import { useQueryClient } from '@tanstack/vue-query'
import { effectScope, watch } from 'vue'
import { t } from '@/core/i18n'
import { accessQuery, useAccess } from '@/features/access/queries'
import { usePendingTarget } from '@/features/open/pending-target'
import { openInvitationPreview } from '@/features/space/invitation-preview'
import { useQueryScope } from '@/scoped-query'
import { useThingLinks } from '@/thinglinks'
import { busy, confirm, notice, toast, toastError } from '@/ui/feedback'

/**
 * 扫码、链接、通知要打开的目标都由这里处理，页面只负责交给 usePendingTarget。
 * 登录和切换企业会离开当前页面，所以放在页面以外。
 * @param settled 切换企业后等回到首页，在那之前打开页面会失败
 */
export function watchOpenTargets(settled: () => Promise<void>) {
  const thinglinks = useThingLinks()
  const queryClient = useQueryClient()
  const pending = usePendingTarget()
  /** 等待时用户可能退出了，或者又扫了别的 */
  const isCurrent = (target: OpenTarget) => pending.current?.target === target

  function giveUp(target: OpenTarget, message?: string) {
    if (!isCurrent(target)) return
    pending.clear()
    if (message) toast(message)
  }

  async function check(target: OpenTarget & { type: 'notification' }) {
    const result = await busy(thinglinks.checkNotification(target.notification))
    if (!isCurrent(target)) return
    if (result === 'mine') pending.confirm()
    else giveUp(target, t(result === 'not-mine' ? 'open.notification.notMine' : 'open.messages.soon'))
  }

  async function enterTenant(target: OpenTarget & { tenantId: string }) {
    // 还不能添加设备，没有必要先让用户换企业
    if (target.type === 'device-claim') return giveUp(target, t('open.deviceClaim.soon'))
    const { step, name = t('space.join.otherTenant') } = await busy(thinglinks.tenants.entryTo(target.tenantId))
    if (!isCurrent(target)) return
    if (step === 'disabled') {
      giveUp(target)
      return void notice(t('space.join.disabled', name))
    }
    if (target.type === 'notification') {
      // 平台已经确认是本人的，切换不用再问；不会替用户加入企业
      if (step === 'join') return giveUp(target, t('open.tenant.left'))
      await busy(thinglinks.tenants.enter(target.tenantId))
      await settled()
      return void toast(t('open.tenant.switched', name))
    }
    const joins = step === 'join'
    if (!await confirm(t(joins ? 'space.join.joinTenant' : 'space.join.switch', name), { action: t(joins ? 'tenant.join.action' : 'tenant.switch') })) return giveUp(target)
    // 登录态一变，session-change 会回首页，暂存的目标走到下一步
    if (isCurrent(target)) await busy(joins ? thinglinks.tenants.join(target.tenantId) : thinglinks.tenants.enter(target.tenantId))
  }

  async function open() {
    await settled()
    const target = pending.take()
    if (target?.type === 'invitation') openInvitationPreview(target.code)
    else if (target) toast(t(target.type === 'device-claim' ? 'open.deviceClaim.soon' : 'open.messages.soon'))
  }

  async function handle({ target, step }: NonNullable<typeof pending.current>) {
    try {
      if (step === 'confirm' && target.type === 'notification') await check(target)
      else if (step === 'enter-tenant' && target.tenantId !== undefined) await enterTenant(target)
      else if (step === 'open') await open()
    }
    catch (error) {
      // 处理时登录失效的，通知要留到重新登录以后
      if (pending.current?.step === step) giveUp(target)
      toastError(error)
    }
  }

  const effects = effectScope(true)
  effects.run(() => {
    const scope = useQueryScope()
    const { data: access } = useAccess()
    // 刚切换时 access 可能还是上一家企业的，所以按当前企业去查有没有
    watch(access, () => pending.onAccess(queryClient.getQueryData(accessQuery(scope.value).queryKey) !== undefined), { immediate: true, flush: 'sync' })
    watch(() => pending.current, current => current && handle(current), { immediate: true })
  })
  return () => effects.stop()
}
