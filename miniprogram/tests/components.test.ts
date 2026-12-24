import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { nextTick } from 'vue'
import { badgeTextOf } from '@/components/tl-badge/badge-text'
import TlBadge from '@/components/tl-badge/tl-badge.vue'
import TlButton from '@/components/tl-button/tl-button.vue'
import TlCodeField from '@/components/tl-code-field/tl-code-field.vue'
import { dialog } from '@/components/tl-dialog/tl-dialog'
import TlIconButton from '@/components/tl-icon-button/tl-icon-button.vue'
import TlListRow from '@/components/tl-list-row/tl-list-row.vue'
import { fitsInRow } from '@/components/tl-segmented/segmented-layout'
import TlSegmented from '@/components/tl-segmented/tl-segmented.vue'
import { shouldClose } from '@/components/tl-sheet/sheet-motion'
import TlSheet from '@/components/tl-sheet/tl-sheet.vue'
import TlSkeleton from '@/components/tl-skeleton/tl-skeleton.vue'
import { indexOf, stepCountOf, valueAt } from '@/components/tl-slider/slider-steps'
import TlSlider from '@/components/tl-slider/tl-slider.vue'
import TlSwitch from '@/components/tl-switch/tl-switch.vue'
import TlTextField from '@/components/tl-text-field/tl-text-field.vue'
import { installLog } from '@/core/log'
import { confirm, notice, toast } from '@/ui/feedback'
import { findAll, mount, textOf } from './support/host'

const uni = {
  showModal: vi.fn(async (_: Record<string, unknown>) => ({ confirm: true, cancel: false })),
  showToast: vi.fn(),
  getAppBaseInfo: vi.fn(() => ({ theme: 'light' })),
}
vi.stubGlobal('uni', uni)

let unmount: (() => void) | undefined
function show(...args: Parameters<typeof mount>) {
  const view = mount(...args)
  unmount = view.unmount
  return view
}
beforeEach(() => {
  vi.clearAllMocks()
  vi.useFakeTimers()
})
afterEach(() => {
  unmount?.()
  unmount = undefined
  vi.useRealTimers()
})
const after = async (ms: number) => {
  await vi.advanceTimersByTimeAsync(ms)
  await nextTick()
}

it('图标按钮：有读屏名称，禁用时不触发', () => {
  const onPress = vi.fn()
  const view = show(TlIconButton, { icon: 'i-tl-plus', label: '添加', onPress })
  view.fire(view.byRole('button')[0]!, 'onClick')
  expect([view.byRole('button')[0]!.props['aria-label'], onPress.mock.calls.length]).toEqual(['添加', 1])
  unmount!()
  const disabled = show(TlIconButton, { icon: 'i-tl-plus', label: '添加', disabled: true, onPress })
  disabled.fire(disabled.byRole('button')[0]!, 'onClick')
  expect(onPress).toHaveBeenCalledOnce()
})

it('按钮加载时读得出来；列表行的小锁读出不能操作的原因', () => {
  expect(show(TlButton, { text: '保存', loading: true }).byRole('button')[0]!.props['aria-label']).toBe('保存 正在加载')
  unmount!()
  const row = show(TlListRow, { title: '绑定设备', navigates: true, locked: '需要空间管理员才能操作' })
  expect(row.byRole('img')[0]!.props['aria-label']).toBe('需要空间管理员才能操作')
})

it('开关：由外面决定位置；禁用和等待时不能点，位置不变', () => {
  const change = vi.fn()
  for (const extra of [{}, { disabled: true }, { waiting: true }]) {
    const view = show(TlSwitch, { 'modelValue': true, 'label': '风机', ...extra, 'onUpdate:modelValue': change })
    const button = view.byRole('switch')[0]!
    view.fire(button, 'onClick')
    expect([button.props['aria-label'], button.props['aria-checked'], !!button.props['aria-disabled']]).toEqual(['风机', true, !!Object.keys(extra).length])
    unmount!()
  }
  expect(change.mock.calls).toEqual([[false]])
})

it('滑块按步长取值：小数不带误差，除不尽时也能拖到最大值', () => {
  const tenth = { min: 0, max: 1, step: 0.1 }
  expect([stepCountOf(tenth), valueAt(3, tenth), indexOf(0.3, tenth), indexOf(0.34, tenth)]).toEqual([10, 0.3, 3, 3])
  const uneven = { min: 5, max: 12, step: 3 }
  expect([stepCountOf(uneven), ...[0, 1, 2, 3].map(index => valueAt(index, uneven)), indexOf(12, uneven)]).toEqual([3, 5, 8, 11, 12, 3])
  expect([indexOf(-9, uneven), indexOf(99, uneven), indexOf(Number.NaN, uneven)]).toEqual([0, 3, 0])
  for (const wrong of [{ min: 0, max: 0, step: 1 }, { min: 0, max: 10, step: 0 }]) expect([stepCountOf(wrong), valueAt(0, wrong), indexOf(5, wrong)]).toEqual([0, 0, 0])
})

it('滑块：拖动时只通知，松手才更新；外面不采纳时弹回；读屏能按步长调', async () => {
  const [update, changing] = [vi.fn(), vi.fn()]
  const view = show(TlSlider, { 'modelValue': 20, 'min': 10, 'max': 30, 'step': 0.5, 'label': '目标温度', 'unit': '℃', 'onUpdate:modelValue': update, 'onChanging': changing })
  const bar = view.byRole('slider')[0]!
  expect([bar.props.max, bar.props.value, bar.props['aria-valuetext']]).toEqual([40, 20, '20℃'])
  view.fire(bar, 'onChanging', { detail: { value: 25 } })
  await nextTick()
  expect([changing.mock.calls, update.mock.calls, bar.props['aria-valuetext']]).toEqual([[[22.5]], [], '22.5℃'])
  view.fire(bar, 'onChange', { detail: { value: 26 } })
  expect(update).toHaveBeenLastCalledWith(23)
  await nextTick()
  await nextTick()
  expect(bar.props.value).toBe(20)

  const [less, more] = view.byRole('button')
  expect(more!.props['aria-label']).toBe('增加 目标温度 20℃')
  view.fire(more!, 'onClick')
  view.fire(less!, 'onClick')
  view.props.modelValue = 30
  await nextTick()
  update.mockClear()
  view.fire(more!, 'onClick')
  view.props.disabled = true
  await nextTick()
  view.fire(less!, 'onClick')
  expect(update).not.toHaveBeenCalled()
})

it('输入框：输入后更新，外面清空时跟着变，说明错误，光标在里面时也读得到', async () => {
  for (const [component, tag] of [[TlTextField, 'input'], [TlCodeField, 'input']] as const) {
    const update = vi.fn()
    const view = show(component, { 'modelValue': '1', 'label': '手机号', 'error': '格式不对', 'onUpdate:modelValue': update })
    const input = findAll(view.root, node => node.tag === tag)[0]!
    view.fire(input, 'onInput', { detail: { value: '12' } })
    expect([update.mock.calls, view.byRole('alert')[0] && textOf(view.byRole('alert')[0]!)]).toEqual([[['12']], '格式不对'])
    expect(input.props['aria-label']).toBe(`${component === TlTextField ? '手机号' : '验证码'} 格式不对`)
    view.props.modelValue = ''
    await nextTick()
    expect(input.props.value).toBe('')
    unmount!()
  }
})

it('分段选择：单选，放不下时竖着排，禁用时不变', async () => {
  expect(fitsInRow(['成员', '管理员'], 30)).toBe(true)
  expect(fitsInRow(['30 分钟', '2 小时', '24 小时', '自定义时长'], 38)).toBe(false)
  const update = vi.fn()
  const options = ['制冷模式', '制热模式', '除湿模式', '送风模式'].map((text, value) => ({ value, text }))
  const view = show(TlSegmented, { 'modelValue': 0, 'label': '模式', options, 'onUpdate:modelValue': update })
  expect(view.byClass('flex-row')).toHaveLength(1)
  expect(view.byRole('radio').map(({ props }) => props['aria-checked'])).toEqual([true, false, false, false])
  view.byRole('radio').slice(0, 2).forEach(node => view.fire(node, 'onClick'))
  view.props.disabled = true
  await nextTick()
  view.fire(view.byRole('radio')[2]!, 'onClick')
  expect(update.mock.calls).toEqual([[1]])
  unmount!()
  expect(show(TlSegmented, { modelValue: 0, label: '模式', options }, { scale: 1.65 }).byClass('flex-col')).toHaveLength(1)
})

it('角标：0 不显示，超过 99 显示“99+”，不传数量是圆点', () => {
  expect([0, -1, Number.NaN, 1, 99, 100].map(badgeTextOf)).toEqual(['', '', '', '1', '99', '99+'])
  expect(show(TlBadge, { count: 0 }).text()).toBe('')
  unmount!()
  expect(show(TlBadge, { count: 120 }).text()).toBe('99+')
  unmount!()
  expect(show(TlBadge).byClass('tl-badge--dot')).toHaveLength(1)
})

it('骨架屏：300 毫秒以后才出现，读屏只读“正在加载”', async () => {
  const view = show(TlSkeleton, { rows: 2 })
  await after(299)
  expect(view.byRole('img')).toHaveLength(0)
  await after(1)
  expect([view.byRole('img')[0]!.props['aria-label'], view.byClass('tl-skeleton__text').length, view.byClass('tl-skeleton__last').length, view.text()]).toEqual(['正在加载', 2, 1, ''])
})

it('底部弹层：点外面、点关闭、往下拉都能关；关闭动画播完才移除', async () => {
  const onClose = vi.fn()
  const view = show(TlSheet, { open: false, title: '选择房间', onClose }, { components: { 'tl-icon-button': TlIconButton }, slots: { default: () => '内容', footer: () => '确定' } })
  expect(view.text()).toBe('')
  view.props.open = true
  await nextTick()
  const panel = () => view.byRole('dialog')[0]!
  expect([view.text(), panel().props['aria-modal'], (panel().props.style as { transform: string }).transform]).toEqual(['选择房间 内容 确定', 'true', 'translateY(100%)'])
  await after(30)
  expect((panel().props.style as { transform: string }).transform).toBe('translateY(0px)')

  view.fire(view.byClass('tl-sheet__mask')[0]!, 'onClick')
  await after(0)
  view.fire(view.byRole('button')[0]!, 'onClick')
  await after(0)
  const head = view.byClass('tl-sheet__head')[0]!
  const swipe = async (distance: number) => {
    view.fire(head, 'onTouchstart', { touches: [{ clientY: 100 }] })
    view.fire(head, 'onTouchmove', { touches: [{ clientY: 100 + distance }] })
    await after(500)
    view.fire(head, 'onTouchend')
    await after(0)
  }
  await swipe(50)
  expect(onClose).toHaveBeenCalledTimes(2)
  await swipe(200)
  expect(onClose).toHaveBeenCalledTimes(3)

  view.props.open = false
  await after(200)
  expect(view.text()).not.toBe('')
  await after(40)
  expect(view.text()).toBe('')
  expect([shouldClose(121, 9_000), shouldClose(60, 100), shouldClose(60, 1_000), shouldClose(10, 1)]).toEqual([true, true, false, false])
})

it('底部弹层：有没保存的内容时先问，不同意就留着，不会重复问', async () => {
  const onClose = vi.fn()
  const view = show(TlSheet, { open: true, title: '编辑', unsaved: true, onClose }, { components: { 'tl-icon-button': TlIconButton } })
  await after(30)
  uni.showModal.mockResolvedValueOnce({ confirm: false, cancel: true })
  const mask = view.byClass('tl-sheet__mask')[0]!
  view.fire(mask, 'onClick')
  view.fire(mask, 'onClick')
  await after(0)
  expect([uni.showModal.mock.calls.length, onClose.mock.calls.length]).toEqual([1, 0])
  view.fire(mask, 'onClick')
  await after(0)
  expect(onClose).toHaveBeenCalledOnce()
})

it('弹窗：区分点了哪个，不能撤销的操作用警示色，深色时换一种', async () => {
  const [light, dark, ...rest] = import.meta.env.VITE_DANGER_COLORS.split(',')
  expect([/^#\w{6}$/.test(light!), /^#\w{6}$/.test(dark!), light === dark, rest]).toEqual([true, true, false, []])
  expect(await dialog({ title: '标题', message: '说明', action: '删除', danger: true })).toBe('action')
  expect(uni.showModal.mock.lastCall![0]).toEqual({ title: '标题', content: '说明', confirmText: '删除', cancelText: '取消', showCancel: true, confirmColor: light })
  uni.getAppBaseInfo.mockReturnValueOnce({ theme: 'dark' })
  await confirm('说明', { danger: true })
  expect(uni.showModal.mock.lastCall![0]).toMatchObject({ confirmText: '确定', confirmColor: dark })

  uni.showModal.mockResolvedValueOnce({ confirm: false, cancel: true }).mockResolvedValueOnce({ confirm: false, cancel: false })
  expect([await dialog({ message: 'a' }), await dialog({ message: 'a' })]).toEqual(['cancel', 'closed'])
  await notice('说明')
  expect(uni.showModal.mock.lastCall![0]).toMatchObject({ showCancel: false })
  expect(uni.showModal.mock.lastCall![0]).not.toHaveProperty('confirmColor')
})

it('弹窗的按钮文字太长时，微信打不开，换成默认的文字并记日志', async () => {
  const logs: string[] = []
  installLog((_, __, message) => logs.push(message))
  await dialog({ message: 'a', action: '输入邀请码', cancel: 'Continue' })
  expect(uni.showModal.mock.lastCall![0]).toMatchObject({ confirmText: '确定', cancelText: 'Continue' })
  expect(logs).toEqual(['按钮文字太长：输入邀请码'])
  installLog(undefined)
})

it('短提示不挡住操作', () => {
  toast('已保存')
  expect(uni.showToast.mock.calls).toEqual([[{ title: '已保存', icon: 'none', duration: 2_000 }]])
})
