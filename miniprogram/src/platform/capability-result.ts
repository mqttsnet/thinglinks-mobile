import type { CapabilityResult } from '@/core/capabilities'
import { t } from '@/core/i18n'
import { log } from '@/core/log'

/** 平台接口失败时给的不是用户能看懂的文字，原因写进日志，界面用通用提示 */
export async function resultOf<T>(name: string, run: () => Promise<T>): Promise<CapabilityResult<T>> {
  try {
    return { type: 'success', value: await run() }
  }
  catch (error) {
    const { errMsg = '', errorMessage = '' } = (error ?? {}) as { errMsg?: string, errorMessage?: string }
    if (/cancel|取消/i.test(`${errMsg} ${errorMessage}`)) return { type: 'cancelled' }
    log.warn('capability', `${name}失败`, error)
    return { type: 'failed', message: t('common.failed') }
  }
}
