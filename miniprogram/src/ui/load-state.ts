import type { StateKind } from '@/components/tl-state-view/tl-state-view.vue'
import type { Ref } from 'vue'
import { computed, isRef } from 'vue'
import { ApiError } from '@/core/api-error'
import { t } from '@/core/i18n'

/** 页面或页面里的一块在显示内容之前的状态，交给 load-state-view 显示 */
export interface LoadState { kind: StateKind, title?: string, message?: string, action?: string, run?: () => void }

/** 要加载的内容，useQuery 的结果可以直接传 */
export interface Loadable { data: Ref<unknown>, error: Ref<Error | null>, refetch: () => unknown }

/** 请求失败时用哪种状态页展示，对应 iOS 和安卓的 LoadState */
function stateKindOf(error: unknown): StateKind {
  if (!(error instanceof ApiError) || error.kind === 'unavailable' || error.kind === 'business') return 'error'
  return error.kind
}

/** 已经有内容时，后台刷新失败继续显示原来的内容；没有内容才显示失败和重试 */
export function loadStateOf({ data, error, refetch }: Loadable): LoadState | undefined {
  if (data.value !== undefined) return undefined
  if (!error.value) return { kind: 'loading' }
  return { kind: stateKindOf(error.value), message: error.value.message, action: t('common.retry'), run: refetch }
}

/** 依次看几份内容，第一份还不能显示的就是页面的状态，都能显示时是 undefined。也可以传已经算好的状态 */
export const useLoadState = (...sources: (Loadable | Ref<LoadState | undefined>)[]) => computed(() => {
  for (const source of sources) {
    const state = isRef(source) ? source.value : loadStateOf(source)
    if (state) return state
  }
  return undefined
})
