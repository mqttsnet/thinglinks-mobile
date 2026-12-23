import type { StateKind } from '@/components/tl-state-view/tl-state-view.vue'
import { ApiError } from '@/core/api-client'

/** 请求失败时用哪种状态页展示，对应 iOS 和安卓的 LoadState */
export function stateKindOf(error: unknown): StateKind {
  if (!(error instanceof ApiError) || error.kind === 'unavailable' || error.kind === 'business') return 'error'
  return error.kind
}
