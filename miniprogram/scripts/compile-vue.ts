import type { Plugin } from 'vite'
import { transformWithEsbuild } from 'vite'
import { compileScript, parse } from 'vue/compiler-sfc'

/** 测试时编译组件。正式构建由 uni-app 编译，测试里没有它的运行环境 */
export const compileVue = (): Plugin => ({
  name: 'thinglinks:compile-vue',
  transform(code, id) {
    if (!id.endsWith('.vue')) return
    const { descriptor, errors } = parse(code, { filename: id })
    if (errors.length) throw errors[0]!
    const { content } = compileScript(descriptor, {
      id,
      inlineTemplate: true,
      genDefaultAs: 'component',
      templateOptions: { compilerOptions: { isCustomElement: tag => tag === 'view' || tag === 'text' } },
    })
    return transformWithEsbuild(`${content}\nexport default component`, `${id}.ts`)
  },
})
