import { language } from './i18n'

const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']

/** 按界面语言显示服务端的时间（yyyy-MM-dd HH:mm:ss），规则由 contracts/cases/date-times.json 约束。有的手机没有 Intl，所以自己写 */
export function dateTimeOf(text: string) {
  const [, year, month, day, time] = /^(\d{4})-(\d{2})-(\d{2})[ T](\d{2}:\d{2})/.exec(text) ?? []
  const name = MONTHS[Number(month) - 1]
  if (!name) return text
  return language.value === 'en-US' ? `${name} ${Number(day)}, ${year}, ${time}` : `${year}-${month}-${day} ${time}`
}
