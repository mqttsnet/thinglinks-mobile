import type { Property } from './thing-model'
import { controlOf, optionsOf } from './thing-model'

/** 占用的格子，手机固定两列 */
const SIZES = ['1x1', '2x1', '2x2'] as const
export type PanelSize = typeof SIZES[number]

/** 面板里的一个组件。取值范围、枚举、写入命令和危险等级不在这里，都从物模型读取 */
export interface PanelItem {
  id: string
  type: string
  size: PanelSize
  title?: string
  icon?: string
  /** 不能移除，也不能换绑定，不影响操作 */
  locked: boolean
  /** 槽位 → 服务编码.属性编码，命令是 cmd:服务编码.命令编码 */
  bind: Record<string, string>
  /** 能绑定多个的组件用它 */
  items: string[]
  options: Record<string, string>
  /** 不认识 type 时换成哪个类型 */
  fallback?: string
}

/** 服务编码.属性编码 → 物模型属性 */
export type Properties = Readonly<Record<string, Property>>

/** rows 里每一行是一个占满整行的组件，或者两个小的。outdated 是版本太低显示不了的，提示用户更新 */
export interface PanelLayout { rows: PanelItem[][], outdated: PanelItem[] }

const SCHEMA = 'tl-panel/1'
const MAX_ITEMS = 60
const MAX_LENGTH = 64 * 1024

const isObject = (value: unknown): value is Record<string, unknown> => typeof value === 'object' && value !== null && !Array.isArray(value)

/** 键名由外部决定，可能正好是对象自带的名称 */
export const ownValue = <T>(record: Readonly<Record<string, T>>, key: string | undefined): T | undefined =>
  key !== undefined && Object.prototype.hasOwnProperty.call(record, key) ? record[key] : undefined

/** 文字、数字、布尔都转成文字 */
const contentOf = (value: unknown) => ['string', 'number', 'boolean'].includes(typeof value) ? String(value) : undefined

function textOf(value: unknown) {
  const text = contentOf(value)
  return text?.trim() ? text : undefined
}

function textsOf(value: unknown): Record<string, string> {
  return Object.fromEntries(Object.entries(isObject(value) ? value : {}).flatMap(([key, item]) => {
    const text = contentOf(item)
    return text === undefined ? [] : [[key, text]]
  }))
}

function titleOf(title: unknown, language: string) {
  if (!isObject(title)) return contentOf(title)
  return textOf(ownValue(title, language)) ?? Object.values(title).map(contentOf).find(text => text !== undefined)
}

function parseItem(item: unknown, language: string): PanelItem | undefined {
  if (!isObject(item)) return undefined
  const [id, type] = [textOf(item.id), textOf(item.type)]
  if (!id || !type) return undefined
  return {
    id,
    type,
    size: SIZES.find(size => size === item.size) ?? '2x1',
    title: titleOf(item.title, language),
    icon: textOf(item.icon),
    locked: textOf(item.lock) === 'true',
    bind: textsOf(item.bind),
    items: (Array.isArray(item.items) ? item.items : []).flatMap(value => contentOf(value) ?? []),
    options: textsOf(item.opt),
    fallback: textOf(item.fallback),
  }
}

/**
 * 解析面板描述，对应共享逻辑的 Panels.parse，规则由 contracts/cases/panel-parse.json 约束。
 * 某一项写错了只跳过这一项。整份看不懂时返回 undefined，这时用缓存或自动面板。
 * @param language 标题有多种语言时用哪种，例如 zh-CN
 */
export function parsePanel(text: string, language: string): PanelItem[] | undefined {
  if (text.length > MAX_LENGTH) return undefined
  let root: unknown
  try {
    root = JSON.parse(text)
  }
  catch {
    return undefined
  }
  if (!isObject(root) || root.schema !== SCHEMA || !Array.isArray(root.items) || root.items.length > MAX_ITEMS) return undefined
  const seen = new Set<string>()
  return root.items.flatMap((item) => {
    const parsed = parseItem(item, language)
    return parsed && !seen.has(parsed.id) && seen.add(parsed.id) ? [parsed] : []
  })
}

const MAX_SEGMENTS = 4
const MAX_STEPS = 200

const numberOf = (text: string | undefined) => text?.trim() ? Number(text) : Number.NaN

/** 滑块从头拖到尾有多少步，太多时对不准，改用输入 */
function stepsOf({ min, max, step }: Property) {
  const size = numberOf(step)
  return (numberOf(max) - numberOf(min)) / (size > 0 ? size : 1)
}

/** 没有指定组件时，这个属性用哪个。规则由 contracts/cases/panel-types.json 约束 */
export function panelTypeOf(property: Property): string {
  switch (controlOf(property)) {
    case 'readonly': return 'read'
    case 'switch': return 'switch'
    case 'select': return optionsOf(property).length <= MAX_SEGMENTS ? 'seg' : 'menu'
    case 'slider': return stepsOf(property) <= MAX_STEPS ? 'slider' : 'number'
    case 'number': return 'number'
    case 'text': return property.datatype === 'DateTime' ? 'datetime' : property.datatype === 'jsonObject' ? 'json' : 'text'
  }
}

/**
 * 按顺序排成行，对应共享逻辑的 Panels.layout，规则由 contracts/cases/panel-layout.json 约束。
 * 不认识的组件依次换成：配置里指定的 → 按绑定的属性自动选的 → 不显示，放进 outdated。
 * @param supported 已经登记的组件类型
 */
export function layoutPanel(items: readonly PanelItem[], supported: ReadonlySet<string>, properties: Properties): PanelLayout {
  const outdated: PanelItem[] = []
  const shown = items.flatMap((item) => {
    const property = ownValue(properties, item.bind.value)
    const type = [item.type, item.fallback, property && panelTypeOf(property)].find(name => name && supported.has(name))
    if (type) return [{ ...item, type }]
    outdated.push(item)
    return []
  })
  const rows: PanelItem[][] = []
  for (let index = 0; index < shown.length; index += rows[rows.length - 1]!.length) {
    const pair = shown.slice(index, index + 2)
    // 单独一个小的会占满整行
    rows.push(pair.length === 2 && pair.every(({ size }) => size === '1x1') ? pair : [shown[index]!])
  }
  return { rows, outdated }
}
