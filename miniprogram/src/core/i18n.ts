import messages from '@/locales/zh-Hans.json'

export type MessageKey = keyof typeof messages

/** 取文案，`{0}`、`{1}` 依次替换为后面的参数。键名与 iOS、安卓一致。 */
export function t(key: MessageKey, ...values: (string | number)[]) {
  return messages[key].replace(/\{(\d)\}/g, (_, index) => String(values[Number(index)]))
}
