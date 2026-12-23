import { focusManager, QueryObserver, VueQueryPlugin } from '@tanstack/vue-query'
import { expect, it, vi } from 'vitest'
import { createSSRApp } from 'vue'
import { createQueryClient } from '@/query-client'

it('没有 window 时，回到前台也会刷新过期的数据', async () => {
  expect(typeof window).toBe('undefined')
  const client = createQueryClient()
  createSSRApp({ render: () => null }).use(VueQueryPlugin, { queryClient: client })
  const queryFn = vi.fn(async () => 1)
  const stop = new QueryObserver(client, { queryKey: ['a'], queryFn, staleTime: 0 }).subscribe(() => undefined)
  await vi.waitFor(() => expect(client.getQueryData(['a'])).toBe(1))
  focusManager.setFocused(false)
  focusManager.setFocused(true)
  await vi.waitFor(() => expect(queryFn).toHaveBeenCalledTimes(2))
  stop()
})
