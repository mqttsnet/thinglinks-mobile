import type { PanelItem, Properties } from '@/features/panel/panels'
import type { Property } from '@/features/panel/thing-model'
import { t } from '@/core/i18n'
import { log } from '@/core/log'
import { ownValue } from '@/features/panel/panels'
import { controlOf } from '@/features/panel/thing-model'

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
  /** 槽位绑定的属性现在的值，没有数据时是 undefined */
  value: (slot: string) => string | undefined
  /** 槽位绑定的属性，没有绑定或者物模型里已经没有时是 undefined */
  property: (slot: string) => Property | undefined
  /** 不能操作：没有权限、设备离线，或者属性本身只读 */
  readOnly: boolean
  /** 最近一次命令的状态，还没有执行过时是 undefined */
  command: CommandState | undefined
  send: (command: string, parameters?: Record<string, string>) => void
}

export function createPanelContext(item: PanelItem, { properties, values, controllable, command, send }: {
  properties: Properties
  values: PanelValues
  controllable: boolean
  command: CommandState | undefined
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
    value: slot => ownValue(values, ownValue(item.bind, slot)),
    readOnly,
    command,
    send(name, parameters = {}) {
      if (readOnly) log.warn('panel', `只读，没有执行：${name}`)
      else send(name, parameters)
    },
  }
}

/** 没有写标题时用属性的名称 */
export const titleOf = ({ item, property }: PanelContext) => item.title ?? property('value')?.propertyName ?? ''

const isNumber = ({ datatype, enumlist }: Property) => (datatype === 'int' || datatype === 'decimal') && !enumlist?.trim()

/** 界面上显示的文字。没有数据、物模型里没有这个属性、类型不对时都是“—” */
export function displayOf({ property, value }: PanelContext, slot: string) {
  const bound = property(slot)
  const text = value(slot)?.trim()
  const isValid = !!bound && !!text && (!isNumber(bound) || Number.isFinite(Number(text)))
  return { text: isValid ? text : t('panel.noValue'), unit: isValid ? bound.unit?.trim() ?? '' : '' }
}

/** 正在执行、失败和没有回应时的说明，成功时没有 */
export function commandHintOf({ command }: PanelContext) {
  if (!command || command === 'success') return ''
  return t(`panel.command.${command}`)
}
