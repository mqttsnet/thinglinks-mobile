import book from './licenses.json'

/** 小程序里用到的一个开源组件。MIT 和 BSD 要求附上版权声明，其他协议没有 */
export interface License { name: string, version: string, license: string, url: string, copyright?: string }

export const licenses: readonly License[] = book.components

/** 协议全文，一段一项。原文按 80 列折行，在手机上会断成长短不齐的行，所以把同一段接起来 */
export const paragraphsOf = ({ license }: License) => ((book.texts as Record<string, string>)[license] ?? '')
  .split('\n\n')
  .map(paragraph => paragraph.trim().replace(/\s+/g, ' '))
  .filter(Boolean)
