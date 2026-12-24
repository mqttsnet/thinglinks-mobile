import { t } from '@/core/i18n'
import { log } from '@/core/log'
import { dangerColor } from '@/platform/theme'

export interface DialogOptions {
  title?: string
  message: string
  /** 不传时是“确定” */
  action?: string
  /** 删除、退出这类不能撤销的操作 */
  danger?: boolean
  /** 不传时是“取消”，传 false 时不显示 */
  cancel?: string | false
}

/** 按钮文字最多 4 个汉字，超过时系统弹窗打不开 */
const fits = (text: string) => Array.from(text).reduce((width, char) => width + (char.charCodeAt(0) > 0xFF ? 2 : 1), 0) <= 8

function labelOf(text: string | undefined, fallback: string) {
  if (!text || fits(text)) return text || fallback
  log.warn('dialog', `按钮文字太长：${text}`)
  return fallback
}

/**
 * 弹窗，对应 iOS 和安卓的 TLDialog。用系统自带的，读屏焦点由系统处理，页面以外也能调用。
 * 返回用户点了哪个，安卓按返回键关掉时是 closed
 */
export async function dialog({ title, message, action, danger, cancel }: DialogOptions): Promise<'action' | 'cancel' | 'closed'> {
  const result = await uni.showModal({
    title,
    content: message,
    confirmText: labelOf(action, t('common.confirm')),
    showCancel: cancel !== false,
    cancelText: labelOf(cancel || undefined, t('common.cancel')),
    ...(danger && { confirmColor: dangerColor() }),
  })
  if (result.confirm) return 'action'
  return result.cancel ? 'cancel' : 'closed'
}
