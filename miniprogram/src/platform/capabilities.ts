import type { PlatformCapabilities } from '@/core/capabilities'
import { UNSUPPORTED } from '@/core/capabilities'
import { createMapService } from './map'
import { createWechatService } from './wechat'

/** 系统能力的唯一实例。换实现只改这里 */
export const capabilities: PlatformCapabilities = {
  ...UNSUPPORTED,
  wechat: createWechatService(),
  map: createMapService(),
}
