import type { NotificationTarget } from './notification-target'
import type { SpaceInvitationCode } from '@/features/space/invitation-code'
import { parseInvitationCode } from '@/features/space/invitation-code'
import { notificationTargetOf } from './notification-target'

/**
 * 扫码、点链接、点通知后要打开的目标，对应共享逻辑的 OpenTarget。
 * tenantId 是目标所属的企业，要先切换过去才能打开。messages 是看不懂的通知，可能来自更新的版本，和企业无关
 */
export type OpenTarget =
  | { type: 'invitation', tenantId: string, code: SpaceInvitationCode }
  | { type: 'device-claim', tenantId: string, code: string }
  | { type: 'notification', tenantId: string, notification: NotificationTarget }
  | { type: 'messages', tenantId?: undefined }

const LINK = 'thinglinks://'

/** 二维码按 scene 识别。增加一种时在这里登记 */
const SCENES = new Map<string, (content: Record<string, unknown>, text: string) => OpenTarget | undefined>([
  ['spaceInvitation', (_, text) => {
    const code = parseInvitationCode(text)
    return code && { type: 'invitation', tenantId: code.tenantId, code }
  }],
  ['deviceClaim', (content) => {
    const [tenantId, code] = [textOf(content.tenantId), textOf(content.code)]
    return tenantId && code ? { type: 'device-claim', tenantId, code } : undefined
  }],
])

/** 链接按 thinglinks:// 后面的名称识别。只接收编号，不接收网址和动作 */
const LINKS = new Map<string, (fields: ReadonlyMap<string, string>) => OpenTarget | undefined>([
  ['notice', (fields) => {
    const notification = notificationTargetOf(fields)
    return notification ? { type: 'notification', tenantId: notification.tenantId, notification } : { type: 'messages' }
  }],
])

const textOf = (value: unknown) => typeof value === 'string' || typeof value === 'number' ? `${value}`.trim() : ''

/** 编码错误时当作没有参数。同名的只取第一个 */
function fieldsOf(query: string) {
  const fields = new Map<string, string>()
  try {
    for (const pair of query.split('&')) {
      const [name = '', ...rest] = pair.split('=')
      const key = decodeURIComponent(name)
      if (key && !fields.has(key)) fields.set(key, decodeURIComponent(rest.join('=').replace(/\+/g, ' ')))
    }
    return fields
  }
  catch {
    return new Map<string, string>()
  }
}

function parseLink(link: string) {
  const [name = '', ...rest] = link.split('?')
  return LINKS.get(name.replace(/\/+$/, ''))?.(fieldsOf(rest.join('?')))
}

function parseScene(text: string) {
  try {
    const content: unknown = JSON.parse(text)
    if (typeof content !== 'object' || content === null || Array.isArray(content)) return undefined
    return SCENES.get(textOf((content as Record<string, unknown>).scene))?.(content as Record<string, unknown>, text)
  }
  catch {
    return undefined
  }
}

/** 不认识时返回 undefined。规则由 contracts/cases/open-targets.json 约束 */
export const parseOpenTarget = (text: string): OpenTarget | undefined => text.startsWith(LINK) ? parseLink(text.slice(LINK.length)) : parseScene(text)

/** 启动参数里的链接，各平台有的解码、有的不解码 */
export function parseLaunchLink(link: string): OpenTarget | undefined {
  const target = parseOpenTarget(link)
  if (target) return target
  try {
    return parseOpenTarget(decodeURIComponent(link))
  }
  catch {
    return undefined
  }
}
