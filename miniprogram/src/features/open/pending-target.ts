import type { OpenTarget } from './open-target'
import type { Session } from '@/core/api-client'
import { defineStore } from 'pinia'
import { shallowRef } from 'vue'
import { useSession } from '@/core/session'

/**
 * 打开目标之前还差哪一步，由 open-coordinator 完成：
 * - sign-in：等用户登录
 * - confirm：请平台确认能不能打开，能就调用 confirm，不能就说明原因并 clear
 * - enter-tenant：切换或加入目标所属的企业
 * - wait-access：等新企业的权限加载
 * - open：可以打开了，用 take 取走
 */
export type OpenStep = 'sign-in' | 'confirm' | 'enter-tenant' | 'wait-access' | 'open'

/**
 * 暂存一个要打开的目标，扫码、链接、通知共用，对应共享逻辑的 PendingTarget。规则由 contracts/cases/pending-target.json 约束。
 * 拿到邀请码就能加入空间，所以只放在内存里，不写进本机、页面地址和日志。
 */
export function createPendingTarget(session: Session | undefined) {
  const current = shallowRef<{ target: OpenTarget, step: OpenStep }>()
  let target: OpenTarget | undefined
  let confirmed = false
  let signedIn = !!session
  let tenantId = session?.tenantId
  let accessReady = false

  function stepTo({ type, tenantId: owner }: OpenTarget): OpenStep {
    if (!signedIn) return 'sign-in'
    // 平台只能在邀请所属的企业里查邀请，所以邀请是先切换、再在预览页确认
    if (type === 'notification' && !confirmed) return 'confirm'
    if (owner !== undefined && owner !== tenantId) return 'enter-tenant'
    return accessReady ? 'open' : 'wait-access'
  }

  /** 没有变化时不通知，否则同一步会执行两次 */
  function publish() {
    const step = target && stepTo(target)
    if (current.value?.target === target && current.value?.step === step) return
    current.value = target && step && { target, step }
  }

  function clear() {
    target = undefined
    publish()
  }

  return {
    current,

    /** 同时只留一个，后来的替换之前的 */
    offer(next: OpenTarget) {
      target = next
      confirmed = false
      publish()
    },

    confirm() {
      confirmed = true
      publish()
    },

    /** 用户取消，或者打不开 */
    clear,

    /** 还不能打开时返回 undefined */
    take() {
      if (current.value?.step !== 'open') return undefined
      const { target: opened } = current.value
      clear()
      return opened
    },

    /** @param expired 登录失效，而不是用户自己退出 */
    onSession(next: Session | undefined, expired: boolean) {
      const previous = signedIn ? tenantId : undefined
      // 很久没打开时，点通知后才发现登录失效，登录后还要接着打开；其他目标不能留给下一个登录的人
      if (!next && !(expired && target?.type === 'notification')) target = undefined
      // 用户自己去了别的企业，不再打扰
      if (next && signedIn && next.tenantId !== previous && target?.tenantId !== undefined && target.tenantId !== next.tenantId) target = undefined
      // 重新登录的可能是另一个人，要重新确认
      if (!next) confirmed = false
      if (!next || next.tenantId !== previous) accessReady = false
      signedIn = !!next
      tenantId = next?.tenantId
      publish()
    },

    /** 当前企业的权限有没有加载好 */
    onAccess(ready: boolean) {
      accessReady = ready
      publish()
    },
  }
}

export const usePendingTarget = defineStore('pending-target', () => createPendingTarget(useSession().session))
