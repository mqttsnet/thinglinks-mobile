import type { Plugin } from 'vite'
import { transformWithEsbuild } from 'vite'
import { compileScript, parse } from 'vue/compiler-sfc'

/** 小程序自带的组件，用到新的加在这里 */
const NATIVE = ['view', 'text', 'slider', 'scroll-view']

/** 测试时编译组件。正式构建由 uni-app 编译，测试里没有它的运行环境 */
export const compileVue = (): Plugin => ({
  name: 'thinglinks:compile-vue',
  transform(code, id) {
    if (!id.endsWith('.vue')) return
    const { descriptor, errors } = parse(code, { filename: id, templateParseOptions: { isCustomElement: tag => NATIVE.includes(tag) } })
    if (errors.length) throw errors[0]!
    const { content } = compileScript(descriptor, {
      id,
      inlineTemplate: true,
      genDefaultAs: 'component',
    })
    return transformWithEsbuild(`${content}\nexport default component`, `${id}.ts`)
  },
})
