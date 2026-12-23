import { t } from '@/core/i18n'

export const toast = (title: string) => uni.showToast({ title, icon: 'none' })

/** 平台接口失败时给的不是 Error，用通用提示 */
export const toastError = (error: unknown) => toast(error instanceof Error ? error.message : t('common.failed'))

export async function confirm(content: string, confirmText = t('common.confirm')) {
  const result = await uni.showModal({ content, confirmText, cancelText: t('common.cancel') })
  return result.confirm
}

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
