import { expect, it, vi } from 'vitest'
import { compileTemplate } from 'vue/compiler-sfc'
import { textScale } from '@/platform/text-size'
import { ariaRole } from '../scripts/aria-role'

const sources = import.meta.glob<string>('../src/**/*.vue', { query: '?raw', import: 'default', eager: true })

it('模板里的 role 编译后多一个微信认识的 aria-role，自己组件的参数不变', () => {
  const compile = (source: string) => compileTemplate({ source, id: 'a', filename: 'a.vue', compilerOptions: { nodeTransforms: [ariaRole], isCustomElement: tag => tag === 'view' } }).code
  expect(compile('<view role="tab" />')).toMatch(/role: "tab",\s+"aria-role": "tab"/)
  const conditional = compile('<view v-if="a"><view v-for="b in c" :role="b ? \'button\' : undefined" /></view>')
  expect(conditional.match(/"aria-role": b \? 'button' : undefined/g)).toHaveLength(1)
  expect(compile('<space-hero :role="role" />')).not.toContain('aria-role')
})

it('冒烟测试能查出读屏读不好的地方', async () => {
  const { unreadableIn } = await vi.importActual<{ unreadableIn: (nodes: object[], isTappable: (node: { tap?: boolean }) => boolean) => string[] }>('./smoke/screen-reader.mjs')
  const node = (attrs: object, children: object[] = [], tap = false) => ({ tag: 'view', attrs, children, tap })
  const button = { role: 'button', ariaRole: 'button' }
  const check = (...nodes: object[]) => unreadableIn(nodes, ({ tap }) => !!tap).map(problem => problem.split('：')[0])

  expect(check(node({ ...button, ariaLabel: '添加' }, [], true), node(button, [{ text: '保存' }], true), node({ ariaHidden: 'true' }, [], true), node({ hoverClass: 'none' }, [{ text: '只看' }], true))).toEqual([])
  expect(check(node(button, [], true))).toEqual(['没有名称'])
  // 装饰图不朗读，不能当作名称
  expect(check(node(button, [node({ ariaHidden: true }, [{ text: '禾' }])], true))).toEqual(['没有名称'])
  expect(check(node({}, [{ text: '保存' }], true))).toEqual(['能点，但是没有 role'])
  expect(check(node({ role: 'button', ariaLabel: '添加' }))).toEqual(['没有 aria-role'])
  expect(check(node({}, [node({ role: 'radio', ariaRole: 'radio' }, [{ text: '成员' }], true)]))).toEqual(['读不出选没选中'])
  expect(check({ ...node({}), tag: 'input' })).toEqual(['没有名称'])
})

it('页面里的字号都跟着用户的设置变', () => {
  const fixed = Object.entries(sources).flatMap(([file, source]) => [...source.matchAll(/(?<![\w-])text-(?:xs|sm|base|lg|\d?xl|\d+rpx)(?![\w-])|font-size:[^;]*/g)].map(([text]) => `${file} ${text}`))
  expect(fixed).toEqual([])
})

it.each([
  ['H5 没有这个设置', {}, 1],
  ['微信直接给倍率', { fontSizeSetting: 22, fontSizeScaleFactor: 1.4 }, 1.4],
  ['微信安卓的标准字号是 16', { fontSizeSetting: 16 }, 1],
  ['只给字号的平台', { fontSizeSetting: 20.4 }, 1.2],
  ['支付宝的名称不同', { hostFontSizeSetting: 20.4 }, 1.2],
  ['调小时不缩小', { fontSizeScaleFactor: 0.94 }, 1],
  ['超过检查过的最大一档', { fontSizeSetting: 40 }, 1.65],
])('字号的倍率：%s', (_, info, scale) => {
  vi.stubGlobal('uni', { getAppBaseInfo: () => info })
  expect(textScale()).toBeCloseTo(scale)
})
