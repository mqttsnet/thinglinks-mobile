import type { StateKind } from '@/components/tl-state-view/tl-state-view.vue'
import { ApiError } from '@/core/api-client'
import { t } from '@/core/i18n'

/** 页面或页面里的一块在显示内容之前的状态，交给 tl-state-view 显示 */
export interface LoadState { kind: StateKind, title?: string, message?: string, action?: string, run?: () => void }

/** 请求失败时用哪种状态页展示，对应 iOS 和安卓的 LoadState */
export function stateKindOf(error: unknown): StateKind {
  if (!(error instanceof ApiError) || error.kind === 'unavailable' || error.kind === 'business') return 'error'
  return error.kind
}

/** 已经有内容时，后台刷新失败继续显示原来的内容；没有内容才显示失败和重试 */
export function loadStateOf(query: { data: unknown, error: Error | null, retry: () => void }): LoadState | undefined {
  if (query.data !== undefined) return undefined
  if (!query.error) return { kind: 'loading' }
  return { kind: stateKindOf(query.error), message: query.error.message, action: t('common.retry'), run: query.retry }
}
