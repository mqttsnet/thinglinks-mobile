import type { SpaceInvitationCode } from './invitation-code'
import { defineStore } from 'pinia'
import { shallowRef } from 'vue'

/**
 * 正在处理的空间邀请。切换企业会清缓存、回首页，邀请码要留到进入新企业以后再打开预览。
 * 拿到邀请码就能加入空间，所以只放在内存里，不写进本机和页面地址。
 */
export const usePendingInvitation = defineStore('pending-invitation', () => {
  const code = shallowRef<SpaceInvitationCode>()

  function set(next: SpaceInvitationCode) {
    code.value = next
  }

  function clear() {
    code.value = undefined
  }

  /** 登录态变化后调用：进了邀请所属的企业就留着，返回 true；退出登录或者进了别的企业就清掉 */
  function keepFor(tenantId: string | undefined) {
    if (code.value && code.value.tenantId === tenantId) return true
    clear()
    return false
  }

  return { code, set, clear, keepFor }
})
