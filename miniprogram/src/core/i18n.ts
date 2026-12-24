import type { Language } from './language'
import { shallowRef } from 'vue'
import english from '@/locales/en.json'
import chinese from '@/locales/zh-Hans.json'

export type MessageKey = keyof typeof chinese

const MESSAGES: Record<Language, Record<MessageKey, string>> = { 'zh-CN': chinese, 'en-US': english }

/** 界面正在用的语言，由 platform/language.ts 决定。平台配置的文字也按它选翻译 */
export const language = shallowRef<Language>('zh-CN')

/** 取文案，`{0}`、`{1}` 依次替换为后面的参数。键名与 iOS、安卓一致。在模板或 computed 里调用，切换语言后会跟着变 */
export function t(key: MessageKey, ...values: (string | number)[]) {
  return MESSAGES[language.value][key].replace(/\{(\d)\}/g, (_, index) => String(values[Number(index)]))
}
