import type { DictData } from '@/features/dict/dict-item'
import type { LoadState } from '@/ui/load-state'
import type { FunctionalComponent } from 'vue'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { h, nextTick } from 'vue'
import TlOptionList from '@/components/tl-option-list/tl-option-list.vue'
import TlSegmented from '@/components/tl-segmented/tl-segmented.vue'
import TlTag from '@/components/tl-tag/tl-tag.vue'
import { ApiError } from '@/core/api-error'
import { language } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useDict } from '@/features/dict/queries'
import ChoiceRow from '@/ui/choice-row/choice-row.vue'
import DictPicker from '@/ui/dict-picker/dict-picker.vue'
import DictTag from '@/ui/dict-tag/dict-tag.vue'
import { createTestApp, network } from './support/app'
import { mount } from './support/host'

const storage = new Map<string, unknown>()
vi.stubGlobal('uni', {
  ...network,
  getStorageSync: (key: string) => storage.get(key) ?? '',
  setStorageSync: (key: string, value: unknown) => { storage.set(key, value) },
  removeStorageSync: (key: string) => { storage.delete(key) },
  getStorageInfoSync: () => ({ keys: [...storage.keys()] }),
})

const LEVELS: DictData[] = [
  { key: '1', name: '提示', i18nJson: '{"en-US":"Notice"}', cssClass: 'badge processing' },
  { key: '2', name: '严重', i18nJson: '{"en-US":"Critical"}', cssClass: 'tag red' },
  { key: '0', name: '旧等级', state: false },
]
const MANY = Array.from({ length: 9 }, (_, index): DictData => ({ key: `${index}`, name: `第 ${index} 种` }))
const load = vi.fn()
const settle = async () => {
  await new Promise(resolve => setTimeout(resolve, 5))
  await nextTick()
}

function start() {
  const app = createTestApp({ dicts: { load } })
  app.run(() => useSession().set({ token: 't', refreshToken: 'r', tenantId: '7' }))
  return app
}
/** 弹层和列表行只留下要看的部分 */
const parts = {
  'tl-tag': TlTag,
  'tl-segmented': TlSegmented,
  'tl-option-list': TlOptionList,
  'choice-row': ChoiceRow,
  'load-state-view': (({ state }) => h('box', { role: 'status', kind: state.kind })) as FunctionalComponent<{ state: LoadState }>,
  'tl-list-row': (({ title, onPress }, { slots }) => h('box', { role: 'button', onClick: onPress }, [title, ' ', slots.trailing?.()])) as FunctionalComponent<{ title: string, onPress: () => void }>,
  'tl-sheet': (({ open }, { slots }) => open ? h('box', { role: 'dialog' }, slots.default?.()) : null) as FunctionalComponent<{ open: boolean }>,
}
const show = (component: Parameters<typeof mount>[0], props: Record<string, unknown>, app = start()) => mount(component, props, { components: parts, app: app.app })

beforeEach(() => {
  vi.clearAllMocks()
  storage.clear()
  load.mockImplementation(async ([type]: string[]) => ({ [type!]: type === 'LEVEL' ? LEVELS : MANY }))
})
afterEach(() => { language.value = 'zh-CN' })

it('标签：取到以前和字典里没有时显示原值，取到后显示名称和颜色，跟着语言变，不重新请求', async () => {
  const app = start()
  const [tag, missing] = [show(DictTag, { type: 'LEVEL', value: '2' }, app), show(DictTag, { type: 'LEVEL', value: '9' }, app)]
  expect(tag.text()).toBe('2')
  await settle()
  expect([tag.text(), tag.byClass('text-danger').length, missing.text()]).toEqual(['严重', 1, '9'])
  language.value = 'en-US'
  await nextTick()
  expect(tag.text()).toBe('Critical')
  expect(load).toHaveBeenCalledOnce()
})

it('取不到时用上次的，没有上次的就显示原值；换企业不会用到别家的', async () => {
  const offline = new ApiError('offline', 'x')
  show(DictTag, { type: 'LEVEL', value: '2' })
  await settle()
  load.mockRejectedValue(offline)
  const app = start()
  const tag = show(DictTag, { type: 'LEVEL', value: '2' }, app)
  await settle()
  expect(tag.text()).toBe('严重')

  storage.clear()
  const other = show(DictTag, { type: 'LEVEL', value: '2' })
  await settle()
  expect(other.text()).toBe('2')
})

it('半小时内取过的不再请求', async () => {
  vi.useFakeTimers()
  const app = start()
  for (const minutes of [0, 29, 2]) {
    await vi.advanceTimersByTimeAsync(minutes * 60_000)
    const page = createPage(app)
    await vi.advanceTimersByTimeAsync(10)
    page.unmount()
  }
  expect(load).toHaveBeenCalledTimes(2)
  vi.useRealTimers()
})
const createPage = (app: ReturnType<typeof start>) => mount({ setup: () => (useDict('LEVEL'), () => null) }, {}, { app: app.app })

it('选择：4 项以内直接列出来，停用的不列，正在用的停用了也要列', async () => {
  const update = vi.fn()
  const picker = show(DictPicker, { 'title': '等级', 'type': 'LEVEL', 'modelValue': '0', 'onUpdate:modelValue': update })
  await settle()
  const texts = () => picker.byRole('radio').map(node => [node.children[0]!.text || node.children[0]!.children[0]?.text, node.props['aria-checked']])
  expect(texts()).toEqual([['提示', false], ['严重', false], ['旧等级', true]])
  picker.fire(picker.byRole('radio')[1]!, 'onClick')
  picker.props.modelValue = '2'
  await nextTick()
  expect([update.mock.calls, texts()]).toEqual([[['2']], [['提示', false], ['严重', true]]])
  // 已经从字典里删掉的，显示原值
  picker.props.modelValue = '7'
  await nextTick()
  expect(texts().at(-1)).toEqual(['7', true])
})

it('选择：更多时点开再选，选完关掉；还没有选时提示选择', async () => {
  const update = vi.fn()
  const picker = show(DictPicker, { 'title': '处理方式', 'type': 'WAY', 'onUpdate:modelValue': update })
  expect(picker.byRole('status')[0]!.props.kind).toBe('loading')
  await settle()
  expect(picker.text()).toContain('处理方式   请选择')
  picker.fire(picker.byRole('button')[0]!, 'onClick')
  await nextTick()
  picker.fire(picker.byRole('radio')[3]!, 'onClick')
  picker.props.modelValue = '3'
  await nextTick()
  expect([update.mock.calls, picker.byRole('dialog').length, picker.text().includes('第 3 种')]).toEqual([[['3']], 0, true])
})
