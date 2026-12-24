/** 平台返回的字典项，字段名与服务端一致 */
export interface DictData {
  key: string
  name?: string | null
  i18nJson?: string | null
  cssClass?: string | null
  state?: boolean | null
}

/** 就是 tl-tag 的颜色 */
export type DictTone = 'neutral' | 'brand' | 'ok' | 'warn' | 'danger'

const TONES = new Map(Object.entries({
  ok: 'success green lime',
  warn: 'warning orange gold yellow volcano',
  danger: 'error danger red magenta',
  brand: 'processing primary blue geekblue cyan purple',
} satisfies Partial<Record<DictTone, string>>).flatMap(([tone, words]) => words.split(' ').map(word => [word, tone as DictTone])))

/** 平台按 PC 的写法配置颜色，例如 `tag red`、`badge success` */
export const dictToneOf = ({ cssClass }: DictData): DictTone =>
  (cssClass ?? '').toLowerCase().split(' ').map(word => TONES.get(word)).find(tone => tone) ?? 'neutral'

/** 停用的不能再选，但旧数据里还会出现，要能显示名称 */
export const isDictEnabled = ({ state }: DictData) => state !== false

/** 对应共享逻辑的 DictItem.text，规则由 contracts/cases/dict-items.json 约束。language 例如 en-US */
export function dictTextOf({ key, name, i18nJson }: DictData, language: string): string {
  try {
    const translated = (JSON.parse(i18nJson || '{}') as Record<string, unknown> | null)?.[language]
    if (typeof translated === 'string' && translated.trim()) return translated
  }
  catch {
    // 配置写错了，用原来的名称
  }
  return name ?? key
}

/** 选择时能用的选项：启用的，加上现在的值。它停用或者被删掉了也要列出来，否则看不出现在是什么；换成别的以后就选不回来了 */
export function dictChoicesOf(items: readonly DictData[], selected: string | undefined): DictData[] {
  const listed = items.filter(item => isDictEnabled(item) || item.key === selected)
  return selected === undefined || listed.some(({ key }) => key === selected) ? listed : [...listed, { key: selected }]
}
