import type { PanelItem, Properties } from '@/features/panel/panels'
import type { Property } from '@/features/panel/thing-model'
import { t } from '@/core/i18n'
import { log } from '@/core/log'
import { ownValue } from '@/features/panel/panels'
import { controlOf, validValueOf } from '@/features/panel/thing-model'

/** 服务编码.属性编码 → 文字。没有的键表示没有数据 */
export type PanelValues = Readonly<Record<string, string>>

/** 命令执行到哪一步 */
export type CommandState = 'waiting' | 'success' | 'failed' | 'timeout'

/**
 * 写属性时 command 是「服务编码.属性编码」，参数是 { 属性编码: 新值 }；执行命令时是「cmd:服务编码.命令编码」。
 * 设备执行完成后 resolve，失败时 reject
 */
export type SendCommand = (command: string, parameters: Record<string, string>) => Promise<unknown>

/** 传给每个面板组件的内容。组件不发请求，不读登录态 */
export interface PanelContext {
  item: PanelItem
  /** 槽位绑定的属性现在的值。没有数据、类型不对、物模型里已经没有时是 undefined */
  value: (slot: string) => string | undefined
  /** 槽位绑定的属性，没有绑定或者物模型里已经没有时是 undefined */
  property: (slot: string) => Property | undefined
  /** 不能操作：没有权限、设备离线，或者属性本身只读 */
  readOnly: boolean
  /** 槽位绑定的那条命令最近一次的状态，还没有执行过时是 undefined。不写槽位时是 value */
  state: (slot?: string) => CommandState | undefined
  send: (command: string, parameters?: Record<string, string>) => void
}

export function createPanelContext(item: PanelItem, { properties, values, controllable, states, send }: {
  properties: Properties
  values: PanelValues
  controllable: boolean
  /** 命令 → 状态 */
  states: ReadonlyMap<string, CommandState>
  send: (command: string, parameters: Record<string, string>) => void
}): PanelContext {
  const property = (slot: string) => ownValue(properties, ownValue(item.bind, slot))
  const bound = property('value')
  // 只绑定命令的组件没有 value，能不能操作只看外面
  const isFixed = ownValue(item.bind, 'value') !== undefined && (!bound || controlOf(bound) === 'readonly')
  const readOnly = !controllable || isFixed
  return {
    item,
    property,
    value(slot) {
      const bound = property(slot)
      return bound && validValueOf(bound, ownValue(values, ownValue(item.bind, slot)))
    },
    readOnly,
    state: (slot = 'value') => states.get(ownValue(item.bind, slot) ?? ''),
    send(name, parameters = {}) {
      if (readOnly) log.warn('panel', `只读，没有执行：${name}`)
      else send(name, parameters)
    },
  }
}

/** 没有写标题时用属性的名称 */
export const titleOf = ({ item, property }: PanelContext) => item.title ?? property('value')?.propertyName ?? property('value')?.propertyCode ?? t('panel.noValue')

/** 界面上显示的文字，没有值时是“—”，也不带单位 */
export function displayOf({ property, value }: PanelContext, slot: string) {
  const text = value(slot)
  return text === undefined ? { text: t('panel.noValue'), unit: '' } : { text, unit: property(slot)?.unit?.trim() ?? '' }
}

/** 正在执行、失败和没有回应时的说明，成功时没有 */
export function commandHintOf(state: CommandState | undefined) {
  if (!state || state === 'success') return ''
  return t(`panel.command.${state}`)
}
