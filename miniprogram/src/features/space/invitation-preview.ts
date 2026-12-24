import type { SpaceInvitationCode } from './invitation-code'
import { navigate } from '@/navigation'

/** 拿到邀请码就能加入空间，所以不写进页面地址，放在内存里交给预览页 */
let passed: SpaceInvitationCode | undefined

export async function openInvitationPreview(code: SpaceInvitationCode) {
  passed = code
  try {
    await navigate('space/preview')
  }
  catch (error) {
    passed = undefined
    throw error
  }
}

/** 预览页打开时取走，只能取一次 */
export function takePreviewCode() {
  const code = passed
  passed = undefined
  return code
}
