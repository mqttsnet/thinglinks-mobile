import type { SpaceInvitationCode } from './invitation-code'

/** 拿到邀请码就能加入空间，所以不写进页面地址，放在内存里交给预览页 */
let passed: SpaceInvitationCode | undefined

export function openInvitationPreview(code: SpaceInvitationCode) {
  passed = code
  uni.navigateTo({ url: '/pages-space/preview/index', fail: () => { passed = undefined } })
}

/** 预览页打开时取走，只能取一次 */
export function takePreviewCode() {
  const code = passed
  passed = undefined
  return code
}
