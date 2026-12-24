import type { ShallowRef } from 'vue'
import type { CancelSignal } from './api-client'
import { shallowRef } from 'vue'
import { AbortController } from './abort'
import { ApiError } from './api-client'

export interface Page<T> { items: T[], hasMore: boolean }

export interface PagerState<T> {
  /** 还没加载过时是 undefined，和“没有内容”区分 */
  items?: T[]
  hasMore: boolean
  refreshing: boolean
  loadingMore: boolean
  /** 第一页加载失败的原因。已有内容时刷新失败也在这里，内容保留 */
  error?: ApiError
  /** 加载更多失败的原因，可以再试一次 */
  moreError?: ApiError
}

export interface Pager<T> {
  state: Readonly<ShallowRef<PagerState<T>>>
  /** 重新从第一页加载，期间保留原来的内容 */
  refresh: () => Promise<void>
  loadMore: () => Promise<void>
  /** 这一项在服务端的列表里没有了，但界面上还留着，例如显示“已绑定” */
  markGone: (key: string) => void
  /** 离开页面时调用，中止没有返回的请求 */
  stop: () => void
}

/**
 * 分页列表，对应共享逻辑的 Pager。规则由 contracts/cases/paging.json 约束。
 * keyOf 用来去掉重复的；fetch 取第几页，从 1 开始
 */
export function createPager<T>({ pageSize, keyOf, fetch }: { pageSize: number, keyOf: (item: T) => string, fetch: (page: number, signal: CancelSignal) => Promise<Page<T>> }): Pager<T> {
  const state = shallowRef<PagerState<T>>({ hasMore: false, refreshing: false, loadingMore: false })
  let gone = new Set<string>()
  /** 每次刷新换一个，之前没返回的请求中止并作废 */
  let running = new AbortController()

  const patch = (change: Partial<PagerState<T>>) => { state.value = { ...state.value, ...change } }

  function distinct(items: T[], known = new Set<string>()) {
    const seen = new Set(known)
    return items.filter((item) => {
      const key = keyOf(item)
      return !seen.has(key) && seen.add(key)
    })
  }

  /** 刷新过或者停止了就不再改状态；不是请求失败的错误交给调用方 */
  async function guarded(controller: AbortController, run: () => Promise<void>, onError: (error: ApiError | undefined) => void) {
    try {
      await run()
    }
    catch (error) {
      if (controller.signal.aborted) return
      onError(error instanceof ApiError ? error : undefined)
      if (!(error instanceof ApiError)) throw error
    }
  }

  return {
    state,

    refresh() {
      running.abort()
      const controller = running = new AbortController()
      const before = gone
      patch({ refreshing: true, loadingMore: false, error: undefined, moreError: undefined })
      return guarded(controller, async () => {
        const { items, hasMore } = await fetch(1, controller.signal)
        if (controller.signal.aborted) return
        // 等待时才消失的要留着，这一页可能还包括它
        gone = new Set([...gone].filter(key => !before.has(key)))
        state.value = { items: distinct(items), hasMore, refreshing: false, loadingMore: false }
      }, error => patch({ refreshing: false, error }))
    },

    async loadMore() {
      const { items, hasMore, loadingMore, refreshing } = state.value
      if (!items || !hasMore || loadingMore || refreshing) return
      const controller = running
      patch({ loadingMore: true, moreError: undefined })
      await guarded(controller, async () => {
        // 从服务端列表里消失的，后面的会往前补，所以按剩下的数量算下一页，否则会漏
        let number = Math.floor(items.filter(item => !gone.has(keyOf(item))).length / pageSize) + 1
        const known = new Set(items.map(keyOf))
        for (;;) {
          const page = await fetch(number++, controller.signal)
          if (controller.signal.aborted) return
          const added = distinct(page.items, known)
          // 这一页可能都显示过了，继续往后找
          if (!added.length && page.hasMore) continue
          patch({ items: [...items, ...added], hasMore: page.hasMore, loadingMore: false })
          return
        }
      }, error => patch({ loadingMore: false, moreError: error }))
    },

    markGone: (key) => { gone = new Set([...gone, key]) },
    stop: () => running.abort(),
  }
}
