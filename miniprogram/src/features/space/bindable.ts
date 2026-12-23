import type { BindableDevice } from './service'

/** 几页合在一起，重复的只留第一个 */
export function mergePages(pages: readonly BindableDevice[][]): BindableDevice[] {
  const seen = new Set<string>()
  return pages.flat().filter(({ deviceIdentification: id }) => !seen.has(id) && seen.add(id))
}

/**
 * 接下来要取第几页。绑定成功的设备会从服务端的列表里消失，后面的往前补，
 * 所以按还没绑定的数量算，直接取下一页会漏掉几台。多取到的由 mergePages 去掉。
 */
export function nextBindablePage(pages: readonly BindableDevice[][], bound: ReadonlySet<string>) {
  const size = pages[0]?.length ?? 0
  const left = mergePages(pages).filter(({ deviceIdentification }) => !bound.has(deviceIdentification)).length
  return size ? Math.floor(left / size) + 1 : 1
}
