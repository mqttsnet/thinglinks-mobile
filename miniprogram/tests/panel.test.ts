import type { Component } from 'vue'
import type { PanelItem, PanelSize } from '@/features/panel/panels'
import type { Property } from '@/features/panel/thing-model'
import type { SendCommand } from '@/panel/context'
import { createRenderer } from '@vue/runtime-core'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { h, nextTick, shallowReactive } from 'vue'
import { installLog } from '@/core/log'
import { crashReporter } from '@/core/monitoring'
import { layoutPanel, panelTypeOf, parsePanel } from '@/features/panel/panels'
import { isSwitchedOn, switchValuesOf } from '@/features/panel/thing-model'
import PanelView from '@/panel/panel-view.vue'
import widgetSource from '@/panel/panel-widget.vue?raw'
import { createPanelRegistry, panelRegistry } from '@/panel/registry'
import layouts from '../../contracts/cases/panel-layout.json'
import parses from '../../contracts/cases/panel-parse.json'
import types from '../../contracts/cases/panel-types.json'
import switches from '../../contracts/cases/switch-values.json'

const itemOf = (id: string, type: string, rest: Partial<PanelItem> = {}): PanelItem => ({ id, type, size: '2x1', locked: false, bind: {}, items: [], options: {}, ...rest })

it.each(parses)('解析面板：$name', ({ text, items }) => {
  // 用例里没有的内容写成 null
  const actual = parsePanel(text, 'zh-CN')?.map(({ title = null, icon = null, fallback = null, ...rest }) => ({ ...rest, title, icon, fallback }))
  expect(actual ?? null).toEqual(items)
})

it.each(layouts)('排列面板：$name', ({ items, supported, properties, rows, outdated }) => {
  const actual = layoutPanel(
    (items as { id: string, type: string, size: string, value?: string, fallback?: string }[]).map(({ id, type, size, value, fallback }) => itemOf(id, type, { size: size as PanelSize, bind: value ? { value } : {}, fallback })),
    new Set(supported),
    properties as unknown as Record<string, Property>,
  )
  expect([actual.rows.map(row => row.map(({ id, type }) => `${id}:${type}`)), actual.outdated.map(({ id }) => id)]).toEqual([rows, outdated])
})

it.each(types)('属性用哪个组件：$name', ({ property, type }) => expect(panelTypeOf(property as Property)).toBe(type))

it.each(switches)('开关的取值：$name', ({ enumlist, on, off, states }) => {
  const values = switchValuesOf({ propertyCode: 'x', datatype: 'string', enumlist })
  expect([values?.on ?? null, values?.off ?? null]).toEqual([on, off])
  for (const [value, state] of Object.entries(states)) expect(isSwitchedOn(values!, value) ?? null).toBe(state)
  if (values) expect(isSwitchedOn(values, undefined)).toBeUndefined()
})

it('登记的类型都有对应的组件，重复登记只记日志', () => {
  const branches = [...widgetSource.matchAll(/item\.type === '([\w-]+)'/g)].map(([, type]) => type)
  expect([...panelRegistry.types].sort()).toEqual(branches.sort())

  const registry = createPanelRegistry()
  registry.register('a')
  registry.register('a')
  expect([[...registry.types], logs]).toEqual([['a'], ['warn panel 重复登记：a']])
})

/** 只记住结构和文字的界面，用来看组件画出了什么 */
interface Node { tag: string, text: string, props: Record<string, unknown>, children: Node[], parent?: Node }
const nodeOf = (tag: string, text = ''): Node => ({ tag, text, props: {}, children: [] })
const { createApp } = createRenderer<Node, Node>({
  createElement: tag => nodeOf(tag),
  createText: text => nodeOf('#text', text),
  createComment: () => nodeOf('#comment'),
  setText: (node, text) => { node.text = text },
  setElementText: (node, text) => { node.children = [nodeOf('#text', text)] },
  patchProp: (node, key, _, value) => { node.props[key] = value },
  parentNode: node => node.parent ?? null,
  nextSibling: node => node.parent?.children[node.parent.children.indexOf(node) + 1] ?? null,
  insert(node, parent, anchor) {
    if (node.parent) node.parent.children.splice(node.parent.children.indexOf(node), 1)
    node.parent = parent
    parent.children.splice(anchor ? parent.children.indexOf(anchor) : parent.children.length, 0, node)
  },
  remove: (node) => { node.parent?.children.splice(node.parent.children.indexOf(node), 1) },
})
const textOf = (node: Node): string => node.tag === '#text' ? node.text : node.children.map(textOf).filter(Boolean).join(' ')
const findAll = (node: Node, match: (node: Node) => boolean): Node[] => [...(match(node) ? [node] : []), ...node.children.flatMap(child => findAll(child, match))]

const PROPERTIES: Record<string, Property> = {
  'env.temperature': { propertyCode: 'temperature', propertyName: '温度', datatype: 'decimal', unit: '℃', method: 'RE' },
  'ctl.power': { propertyCode: 'power', propertyName: '总开关', datatype: 'string', enumlist: '[on,off]', method: 'RW' },
}
const TEMPERATURE = itemOf('t', 'read', { size: '1x1', bind: { value: 'env.temperature' } })
const POWER = itemOf('p', 'switch', { size: '1x1', bind: { value: 'ctl.power' } })

let logs: string[]
let unmount: (() => void) | undefined
beforeEach(() => {
  logs = []
  installLog((level, tag, message) => logs.push(`${level} ${tag} ${message}`))
  vi.stubGlobal('uni', {})
  vi.useFakeTimers()
})
afterEach(() => {
  unmount?.()
  unmount = undefined
  crashReporter.install(undefined)
  installLog(undefined)
  vi.useRealTimers()
})

function show(items: PanelItem[], options: { values?: Record<string, string>, controllable?: boolean, large?: boolean, send?: SendCommand } = {}) {
  const props = shallowReactive({ items, properties: PROPERTIES, values: {}, controllable: true, timeout: 5_000, send: vi.fn(async () => undefined) as SendCommand, ...options })
  const root = nodeOf('root')
  const card: Component = (_, { slots }) => h('card', null, slots.default?.())
  const app = createApp({ render: () => h(PanelView, props) })
  app.component('tl-card', card)
  app.mount(root)
  unmount = () => app.unmount()
  const button = () => findAll(root, ({ props }) => props.role === 'switch')[0]!
  return {
    props,
    text: () => textOf(root),
    rows: () => findAll(root, ({ props }) => props.class === 'flex gap-3').map(row => row.children.filter(({ tag }) => tag === 'view').length),
    button,
    isOn: () => button().props['aria-checked'],
    press: async () => {
      (button().props.onClick as () => void)()
      await nextTick()
    },
  }
}
const settle = async () => {
  await vi.advanceTimersByTimeAsync(0)
  await nextTick()
}

it('显示标题、数值和单位，没有写标题时用属性名称', () => {
  const panel = show([itemOf('s', 'section', { title: '环境', options: { note: '每分钟上报' } }), TEMPERATURE, itemOf('u', 'read', { title: '室温', bind: TEMPERATURE.bind })], { values: { 'env.temperature': '26.5' } })
  expect(panel.text()).toBe('环境 每分钟上报 温度 26.5 ℃ 室温 26.5 ℃')
})

it.each([
  ['没有数据', {}, 'env.temperature'],
  ['类型不对', { 'env.temperature': 'abc' }, 'env.temperature'],
  ['空白', { 'env.temperature': ' ' }, 'env.temperature'],
  ['物模型里没有这个属性', { 'env.gone': '1' }, 'env.gone'],
  ['属性编码正好是对象自带的名称', {}, 'constructor'],
])('缺数据时显示“—”，也不带单位：%s', (_, values, value) => {
  expect(show([itemOf('t', 'read', { title: '温度', bind: { value } })], { values }).text()).toBe('温度 —')
})

it('两个小的排一行，大字号改成一列', () => {
  expect(show([TEMPERATURE, POWER]).rows()).toEqual([2])
  unmount!()
  expect(show([TEMPERATURE, POWER], { large: true }).rows()).toEqual([1, 1])
  unmount!()
  vi.stubGlobal('uni', { getAppBaseInfo: () => ({ fontSizeSetting: 23 }) })
  expect(show([TEMPERATURE, POWER]).rows()).toEqual([1, 1])
})

it('不认识的组件换成能用的，实在不行就提示更新', () => {
  const panel = show([itemOf('p', 'seg', { bind: POWER.bind }), itemOf('a', 'hologram'), itemOf('b', 'orb')], { values: { 'ctl.power': 'ON' } })
  expect(panel.text()).toBe('总开关 有 2 项功能需要更新 App 才能使用')
  expect(panel.isOn()).toBe(true)
})

it('开关：等待时先显示新位置，不能再点；成功后保持，直到设备上报', async () => {
  let done: (() => void) | undefined
  const send = vi.fn(() => new Promise<void>((resolve) => { done = resolve }))
  const panel = show([POWER], { values: { 'ctl.power': 'off' }, send })
  expect(panel.isOn()).toBe(false)
  await panel.press()
  await panel.press()
  expect(send.mock.calls).toEqual([['ctl.power', { power: 'on' }]])
  expect([panel.isOn(), panel.text()]).toEqual([true, '总开关 正在执行'])
  done!()
  await settle()
  expect([panel.isOn(), panel.text()]).toEqual([true, '总开关'])
  panel.props.values = { 'ctl.power': 'OFF' }
  await nextTick()
  expect(panel.isOn()).toBe(false)
})

it.each([
  ['执行失败', () => new Promise((_, reject) => setTimeout(() => reject(new Error('拒绝 token=abc')), 100)), 100],
  ['设备没有回应', () => new Promise(resolve => setTimeout(resolve, 6_000)), 5_000],
] as [string, SendCommand, number][])('开关：%s时弹回，可以再点', async (hint, send, delay) => {
  const panel = show([POWER], { values: { 'ctl.power': 'off' }, send })
  await panel.press()
  await vi.advanceTimersByTimeAsync(delay)
  await settle()
  expect([panel.isOn(), panel.text()]).toEqual([false, `总开关 ${hint}`])
  // 超时以后才到的结果不再理会
  await vi.advanceTimersByTimeAsync(2_000)
  expect(panel.text()).toBe(`总开关 ${hint}`)
  await panel.press()
  expect(panel.text()).toBe('总开关 正在执行')
  expect(logs.join()).not.toContain('abc')

  // 后来设备上报了，以上报的为准，不再显示上一次的结果
  await vi.advanceTimersByTimeAsync(delay)
  await settle()
  panel.props.values = { 'ctl.power': 'on' }
  await nextTick()
  expect([panel.isOn(), panel.text()]).toEqual([true, '总开关'])
})

it('只读时不能操作；锁定的可以操作；没有数据时可以打开', async () => {
  const readOnly = show([POWER], { values: { 'ctl.power': 'on' }, controllable: false })
  await readOnly.press()
  expect([readOnly.props.send, readOnly.button().props['aria-disabled'], readOnly.isOn()]).toEqual([readOnly.props.send, true, true])
  expect(readOnly.props.send).not.toHaveBeenCalled()
  unmount!()

  const locked = show([{ ...POWER, locked: true }])
  expect(locked.text()).toBe('总开关 —')
  await locked.press()
  expect(locked.props.send).toHaveBeenCalledWith('ctl.power', { power: 'on' })
  unmount!()

  // 配置成开关，但属性只读，或者看不出哪个是开
  PROPERTIES['ctl.mode'] = { propertyCode: 'mode', propertyName: '模式', datatype: 'string', enumlist: '[COOL,HEAT]', method: 'RW' }
  const wrong = show([itemOf('m', 'switch', { bind: { value: 'ctl.mode' } })], { values: { 'ctl.mode': 'COOL' } })
  await wrong.press()
  expect(wrong.text()).toBe('模式 —')
  expect(wrong.props.send).not.toHaveBeenCalled()
})

it('一个组件出错不影响其他组件，错误上报一次', async () => {
  const reports: unknown[] = []
  crashReporter.install({ record: ({ message, context }) => reports.push([message, context]), setUser: () => undefined })
  // 组件读备注时才出错
  const section = itemOf('b', 'section', { title: '坏的', options: new Proxy({}, { get: () => { throw new Error('坏了') } }) })
  const panel = show([section, TEMPERATURE], { values: { 'env.temperature': '1' } })
  await settle()
  expect(panel.text()).toBe('坏的 — 温度 1 ℃')
  expect(reports).toEqual([['坏了', { panel: 'section' }]])
})
