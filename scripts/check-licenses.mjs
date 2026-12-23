// 检查当前目录的 npm 依赖（含间接依赖）是否都是允许的协议。规则见 docs/CONVENTIONS.md 第 12 节。
//   cd miniprogram && node ../scripts/check-licenses.mjs
import { execFileSync } from 'node:child_process'

// CC-BY-4.0 只用于 caniuse-lite 这类数据包，不会打进产物
const ALLOWED = new Set(['Apache-2.0', 'MIT', 'ISC', 'BSD-2-Clause', 'BSD-3-Clause', 'BlueOak-1.0.0', 'CC0-1.0', '0BSD', 'Zlib', 'CC-BY-4.0'])
/** 没有按 SPDX 写法填写协议的包 */
const ALIASES = { 'Apache 2.0': 'Apache-2.0' }

/** 支持 `A OR B`（满足一个即可）和 `A AND B`（要全部满足） */
const allowed = license => license.replaceAll(/[()]/g, '').split(' OR ')
  .some(option => option.split(' AND ').every(name => ALLOWED.has(ALIASES[name.trim()] ?? name.trim())))

const report = JSON.parse(execFileSync('pnpm', ['licenses', 'list', '--json'], { encoding: 'utf8', maxBuffer: 64 * 1024 * 1024 }))
const rejected = Object.entries(report).filter(([license]) => !allowed(license))
if (rejected.length) {
  console.error(`以下依赖的协议不在允许范围内：\n${rejected.map(([license, packages]) => `  ${license}：${packages.map(item => item.name).join('、')}`).join('\n')}`)
  process.exit(1)
}
console.log(`协议检查通过，共 ${Object.values(report).flat().length} 个依赖`)
