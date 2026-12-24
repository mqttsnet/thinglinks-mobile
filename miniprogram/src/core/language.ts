/** 界面支持的语言，和平台的写法一致 */
export const LANGUAGES = ['zh-CN', 'en-US'] as const
export type Language = typeof LANGUAGES[number]

const primaryOf = (tag: string) => tag.split(/[-_]/)[0]!.toLowerCase()

/**
 * 对应共享逻辑的 AppLanguage.resolve，规则由 contracts/cases/languages.json 约束。
 * @param chosen 用户选过的，没有选过时跟随系统
 * @param system 系统语言，按用户的偏好排列
 */
export function resolveLanguage(chosen: string | null | undefined, system: readonly string[]): Language {
  return LANGUAGES.find(language => language === chosen)
    ?? system.map(tag => LANGUAGES.find(language => primaryOf(language) === primaryOf(tag))).find(language => language)
    ?? 'zh-CN'
}
