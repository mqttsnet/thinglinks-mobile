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

/** 没有配置面板时，按物模型自动选择控件。规则由 contracts/cases/thing-model.json 约束。 */
export function controlOf(property: Property): Control {
  if (!property.method?.includes('W')) return 'readonly'
  const options = optionsOf(property)
  if (options.length === 2) return 'switch'
  if (options.length) return 'select'
  if (property.datatype === 'int' || property.datatype === 'decimal') return property.min && property.max ? 'slider' : 'number'
  return 'text'
}
