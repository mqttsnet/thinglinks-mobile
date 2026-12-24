import { RequestCancelled } from '@/core/api-client'
import { t } from '@/core/i18n'

export const toast = (title: string) => uni.showToast({ title, icon: 'none' })

/** 平台接口失败时给的不是 Error，用通用提示。取消不是错误，不提示 */
export function toastError(error: unknown) {
  if (!(error instanceof RequestCancelled)) toast(error instanceof Error ? error.message : t('common.failed'))
}

/** 小程序后台没有声明剪贴板，或者用户不同意时会失败，不能没有反应 */
export const copyText = (data: string) => uni.setClipboardData({ data, success: () => toast(t('common.copied')), fail: toastError })

/** 微信限制按钮文字最多 4 个字 */
export async function confirm(content: string, confirmText = t('common.confirm')) {
  const result = await uni.showModal({ content, confirmText, cancelText: t('common.cancel') })
  return result.confirm
}

/** 只需要知道、不用选择的说明 */
export const notice = (content: string) => uni.showModal({ content, confirmText: t('common.confirm'), showCancel: false })

/** 从底部弹出几个选项，返回选中的那一项。微信最多 6 项，用户取消时返回 undefined */
export const choose = <T extends { text: string }>(options: readonly T[]) => new Promise<T | undefined>((resolve) => {
  uni.showActionSheet({
    itemList: options.map(({ text }) => text),
    success: ({ tapIndex }) => resolve(options[tapIndex]),
    fail: () => resolve(undefined),
  })
})

/** 没有按钮可以显示加载时使用，同时防止重复点击 */
export async function busy<T>(task: Promise<T>) {
  uni.showLoading({ title: t('common.loading'), mask: true })
  try {
    return await task
  }
  finally {
    uni.hideLoading()
  }
}
