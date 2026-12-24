import type { CapabilityResult } from '@/core/capabilities'
import type { NotificationType } from '@/features/open/notification-target'

/** 小程序没有推送，只能在用户点击时按模板订阅，每次订阅收一条。还没有申请模板，所以都返回不支持 */
export const push = {
  available: () => false,
  subscribe: async (_scene: NotificationType): Promise<CapabilityResult<void>> => ({ type: 'unsupported' }),
}
