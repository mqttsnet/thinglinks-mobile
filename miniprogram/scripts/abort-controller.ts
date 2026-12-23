import type { Plugin } from 'vite'
import { fileURLToPath } from 'node:url'

const IMPLEMENTATION = fileURLToPath(new URL('../src/core/abort.ts', import.meta.url))

/**
 * 请求库每次查询都会 new AbortController()，小程序没有这个对象，所有查询都会失败。
 * 抖音不允许往全局挂东西，所以只在打包它时加一句 import，不影响其他代码。
 */
export const abortController = (): Plugin => ({
  name: 'thinglinks:abort-controller',
  enforce: 'pre',
  transform(code, id) {
    if (!/@tanstack[/\\]query-core[/\\]/.test(id) || !/\bAbort(?:Controller|Signal)\b/.test(code)) return
    return { code: `import { AbortController, AbortSignal } from ${JSON.stringify(IMPLEMENTATION)};${code}`, map: null }
  },
})
