import type { LoadState } from '@/ui/load-state'
import { beforeEach, expect, it, vi } from 'vitest'
import { nextTick, ref } from 'vue'
import TlOptionList from '@/components/tl-option-list/tl-option-list.vue'
import { ApiError } from '@/core/api-error'
import { guarded } from '@/features/space/permission'
import { useLoadState } from '@/ui/load-state'
import { useOnce } from '@/ui/once'
import { mount } from './support/host'

const uni = { showToast: vi.fn() }
vi.stubGlobal('uni', uni)
beforeEach(() => vi.clearAllMocks())

it('页面状态：依次看每一份内容；有内容以后，刷新失败继续显示', () => {
  const content = () => ({ data: ref<unknown>(), error: ref<Error | null>(null), refetch: vi.fn() })
  const [first, second, denied] = [content(), content(), ref<LoadState>()]
  const state = useLoadState(first, denied, second)
  expect(state.value).toEqual({ kind: 'loading' })
  first.error.value = new ApiError('offline', '没有网络')
  expect(state.value).toMatchObject({ kind: 'offline', message: '没有网络', action: '重试' })
  state.value!.run!()
  expect(first.refetch).toHaveBeenCalledOnce()

  first.data.value = 'a'
  expect(state.value).toEqual({ kind: 'loading' })
  denied.value = { kind: 'forbidden' }
  expect(state.value).toEqual({ kind: 'forbidden' })
  denied.value = undefined
  second.error.value = new ApiError('business', '不行')
  expect(state.value?.kind).toBe('error')
  second.data.value = null
  expect(state.value).toBeUndefined()
})

it('内容只填一次，后台刷新不覆盖', async () => {
  const source = ref<string>()
  const filled: string[] = []
  const done = useOnce(() => source.value, value => filled.push(value))
  expect(done.value).toBe(false)
  for (const value of ['a', 'b']) {
    source.value = value
    await nextTick()
  }
  expect([filled, done.value]).toEqual([['a'], true])
})

it('要有权限的操作：没有资源权限不显示，身份不够显示小锁并说明原因', () => {
  const run = vi.fn()
  const results = (['granted', 'hidden', 'needs-admin', 'needs-owner'] as const).map((permission) => {
    const { visible, locked, press } = guarded(permission, run)
    press()
    return [visible, locked]
  })
  expect(results).toEqual([[true, undefined], [false, undefined], [true, '需要空间管理员才能操作'], [true, '需要空间所有者才能操作']])
  expect(run).toHaveBeenCalledOnce()
  expect(uni.showToast.mock.calls.map(([{ title }]) => title)).toEqual(['需要空间管理员才能操作', '需要空间所有者才能操作'])
})

it('选项列表：单选，再点同一项也通知，禁用时不通知', async () => {
  const update = vi.fn()
  const view = mount(TlOptionList, { 'modelValue': '', 'label': '房间', 'options': [{ value: '', text: '不分配' }, { value: '1', text: '泵房' }], 'onUpdate:modelValue': update })
  expect([view.text(), view.byRole('radio').map(({ props }) => props['aria-checked'])]).toEqual(['不分配 泵房', [true, false]])
  view.byRole('radio').forEach(node => view.fire(node, 'onClick'))
  view.props.disabled = true
  await nextTick()
  view.fire(view.byRole('radio')[1]!, 'onClick')
  expect(update.mock.calls).toEqual([[''], ['1']])
  view.unmount()
})
