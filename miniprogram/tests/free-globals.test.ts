import { parseAst } from 'vite'
import { expect, it, vi } from 'vitest'

const { freeGlobals } = await vi.importActual<{ freeGlobals: (ast: unknown) => { name: string }[] }>('../scripts/free-globals.mjs')

const namesIn = (code: string) => freeGlobals(parseAst(code)).map(({ name }) => name)

it.each([
  ['直接使用', 'const c = new AbortController()', ['AbortController']],
  ['读属性', 'window.x; localStorage.getItem("a")', ['window', 'localStorage']],
  ['函数里、默认值里也算', 'const f = (a = new URL("")) => { class A { b = document.c } return A }', ['URL', 'document']],
  ['简写属性', 'const a = { TextEncoder }', ['TextEncoder']],
])('没有声明的全局对象：%s', (_, code, expected) => {
  expect(namesIn(code)).toEqual(expected)
})

it.each([
  ['同名的属性、方法、键', 'const a = { window: 1, fetch() {} }; a.document; a.fetch(); class B { URL() {} }'],
  ['自己声明的', 'import { AbortController } from "x"; new AbortController(); function URL() {} new URL(); const { document: d } = {}; d'],
  ['参数和 catch', 'const f = ({ window }, [document], ...self) => { try { window } catch (fetch) { fetch; document; self } }'],
  ['先用 typeof 判断过', 'typeof window !== "undefined" && window.x; const g = typeof globalThis === "object" ? globalThis : {}; if (typeof atob === "function") atob("")'],
])('不误报：%s', (_, code) => {
  expect(namesIn(code)).toEqual([])
})
