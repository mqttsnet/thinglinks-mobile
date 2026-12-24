/** 物模型属性，字段名与服务端一致 */
export interface Property {
  propertyCode: string
  propertyName?: string
  datatype: string
  enumlist?: string
  min?: string
  max?: string
  step?: string
  unit?: string
  method?: string
}

export type Control = 'readonly' | 'switch' | 'select' | 'slider' | 'number' | 'text'

/** 枚举取值，服务端格式为 `[ON,OFF]` */
export function optionsOf(property: Property) {
  return (property.enumlist ?? '').trim().replace(/^\[|\]$/g, '').split(',').map(item => item.trim()).filter(Boolean)
}

/** CLOSED 是合闸，所以是开；CLOSE 是关闭，所以是关 */
const ON_WORDS = ['ON', '1', 'OPEN', 'TRUE', 'RUN', 'CLOSED']
const OFF_WORDS = ['OFF', '0', 'CLOSE', 'FALSE', 'STOP', 'OPENED']

/** 开关的两个取值，下发时原样使用 */
export interface SwitchValues { on: string, off: string }

/** 看不出哪个是开、哪个是关时返回 undefined，不能用开关。规则由 contracts/cases/switch-values.json 约束 */
export function switchValuesOf(property: Property): SwitchValues | undefined {
  const values = optionsOf(property)
  const on = values.find(value => ON_WORDS.includes(value.toUpperCase()))
  const off = values.find(value => OFF_WORDS.includes(value.toUpperCase()))
  return values.length === 2 && on && off ? { on, off } : undefined
}

/** 当前是不是打开，认不出来时返回 undefined */
export function isSwitchedOn({ on, off }: SwitchValues, value: string | undefined) {
  const current = value?.toUpperCase()
  if (current === on.toUpperCase()) return true
  return current === off.toUpperCase() ? false : undefined
}

/** 不用自带的解析，各平台对 1f、0x10、Infinity 的处理不一样 */
const NUMBER = /^[+-]?(?:\d+\.?\d*|\.\d+)(?:e[+-]?\d+)?$/i

/** 能显示的值。没有数据，或者数值属性上报的不是数字时是 undefined，界面显示“—”。规则由 contracts/cases/property-values.json 约束 */
export function validValueOf(property: Property, text: string | null | undefined) {
  const value = text?.trim()
  const isNumber = (property.datatype === 'int' || property.datatype === 'decimal') && !optionsOf(property).length
  return value && (!isNumber || NUMBER.test(value)) ? value : undefined
}

/** 没有配置面板时，按物模型自动选择控件。规则由 contracts/cases/thing-model.json 约束。 */
export function controlOf(property: Property): Control {
  if (!property.method?.includes('W')) return 'readonly'
  if (switchValuesOf(property)) return 'switch'
  if (optionsOf(property).length) return 'select'
  if (property.datatype === 'int' || property.datatype === 'decimal') return property.min?.trim() && property.max?.trim() ? 'slider' : 'number'
  return 'text'
}
