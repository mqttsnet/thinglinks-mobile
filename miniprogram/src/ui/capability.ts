import type { CapabilityResult } from '@/core/capabilities'
import { t } from '@/core/i18n'
import { toast } from './feedback'

/** 取出结果。不支持和失败时提示用户，取消时不提示，这三种都返回 undefined */
export function valueOf<T>(result: CapabilityResult<T>): T | undefined {
  if (result.type === 'success') return result.value
  if (result.type === 'unsupported') toast(t('capability.unsupported'))
  if (result.type === 'failed') toast(result.message)
  return undefined
}
