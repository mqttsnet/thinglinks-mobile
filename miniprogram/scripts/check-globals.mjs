// 检查小程序产物有没有用到平台没有的全局对象，例如 AbortController、URL、window。
// 开发者工具和 H5 都有这些对象，只有真机才会报错，所以在构建后检查。
// 用法：node scripts/check-globals.mjs mp-weixin [mp-alipay …]，不写平台就检查全部
import { existsSync, readdirSync, readFileSync } from 'node:fs'
import { join, relative } from 'node:path'
import { fileURLToPath } from 'node:url'
import { parseAst } from 'vite'
import { freeGlobals } from './free-globals.mjs'

const DIST = fileURLToPath(new URL('../dist/build', import.meta.url))
const PLATFORMS = ['mp-weixin', 'mp-alipay', 'mp-toutiao']

/** JavaScript 自带的，以及三个平台都提供的 */
const AVAILABLE = new Set([
  ...'Array Boolean Date Error Function Infinity JSON Map Math NaN Number Object Promise Proxy Reflect RegExp Set String Symbol WeakMap WeakSet'.split(' '),
  ...'ArrayBuffer DataView Int8Array Uint8Array Uint8ClampedArray Int16Array Uint16Array Int32Array Uint32Array Float32Array Float64Array'.split(' '),
  ...'EvalError RangeError ReferenceError SyntaxError TypeError URIError'.split(' '),
  ...'arguments decodeURI decodeURIComponent encodeURI encodeURIComponent isFinite isNaN parseFloat parseInt undefined'.split(' '),
  ...'clearInterval clearTimeout console setInterval setTimeout'.split(' '),
  ...'App Behavior Component Page exports getApp getCurrentPages module require'.split(' '),
])
const OWN = { 'mp-weixin': ['wx'], 'mp-alipay': ['my'], 'mp-toutiao': ['tt'] }

/** 确认过不会出问题的写法，必须写原因。按前后的代码匹配，同一个对象出现在别处仍然会报 */
const ALLOWED = [
  { name: 'global', code: /\bglobal\.create(?:App|PluginApp|SubpackageApp|IndependentSubpackageApp)\s*=/, reason: 'uni-app 运行时自己的入口' },
  { name: 'globalThis', code: /"Deno"\s*in globalThis/, reason: '请求库判断是不是服务端，小程序没有 window，前半句已经成立，执行不到这里' },
  { name: 'globalThis', code: /globalThis\.document\)/, reason: '请求库在没有设置前后台状态时才会读，src/app/query-client.ts 启动时已经设置' },
]
const isAllowed = (name, around) => ALLOWED.some(item => item.name === name && item.code.test(around))

const filesOf = dir => readdirSync(dir, { withFileTypes: true }).flatMap((item) => {
  const path = join(dir, item.name)
  if (item.isDirectory()) return filesOf(path)
  return item.name.endsWith('.js') ? [path] : []
})

const platforms = process.argv.slice(2)
let problems = 0
for (const platform of platforms.length ? platforms : PLATFORMS) {
  const root = join(DIST, platform)
  if (!existsSync(root)) throw new Error(`没有找到 ${platform} 的产物，请先构建`)
  for (const file of filesOf(root)) {
    const code = readFileSync(file, 'utf8')
    for (const { name, start } of freeGlobals(parseAst(code))) {
      const around = code.slice(Math.max(0, start - 20), start + 60).replace(/\s+/g, ' ')
      if (AVAILABLE.has(name) || OWN[platform]?.includes(name) || isAllowed(name, around)) continue
      problems++
      console.error(`${platform}/${relative(root, file)}：${name}  …${around}…`)
    }
  }
}
if (problems) {
  console.error(`\n有 ${problems} 处用到小程序没有的全局对象，真机上会报错。确认不会执行到的，在 scripts/check-globals.mjs 的 ALLOWED 里写明原因`)
  process.exit(1)
}
console.log('没有用到小程序缺少的全局对象')
