/** 只表示怎么提醒，打开哪个页面由平台返回。编号三端一致，不能改 */
const TYPES = ['alarm_urgent', 'alarm', 'todo', 'message'] as const
export type NotificationType = typeof TYPES[number]

/**
 * 推送里带的内容，只有编号，没有正文、网址和要执行的动作。
 * bindingId 是推送发给哪次登录，不能用来判断通知是谁的：同一个人重新登录后它也会变
 */
export interface NotificationTarget { id: string, tenantId: string, bindingId: string, type: NotificationType }

const VERSION = '1'

/** 版本或类型不认识、缺少编号时返回 undefined，这时打开消息列表 */
export function notificationTargetOf(fields: ReadonlyMap<string, string>): NotificationTarget | undefined {
  const field = (name: string) => fields.get(name)?.trim() ?? ''
  const type = TYPES.find(item => item === field('type'))
  if (fields.get('v') !== VERSION || !type || !field('id') || !field('tenantId')) return undefined
  return { id: field('id'), tenantId: field('tenantId'), bindingId: field('bindingId'), type }
}

/** 用通知编号向平台确认是不是当前登录的人的，不是返回 false。服务端还没有接口，先留着 */
export type NotificationConfirmer = (target: NotificationTarget) => Promise<boolean>

/** unsupported：还没有接入，不能当成本人的 */
export type NotificationCheck = 'mine' | 'not-mine' | 'unsupported'
