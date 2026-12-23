// 由 contracts/app-resources.json 生成 App 和小程序的资源编码常量。
//   node scripts/generate-resources.mjs           重新生成
//   node scripts/generate-resources.mjs --check   只检查是否最新，有差异时退出码为 1
import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..')
const NOTE = '由 scripts/generate-resources.mjs 生成，不要手改'
const { resources } = JSON.parse(readFileSync(join(ROOT, 'contracts/app-resources.json'), 'utf8'))

/** mobile:space:add → ['space', 'add'] */
const words = code => code.split(':').slice(1)
const camel = code => words(code).map((word, index) => index ? word[0].toUpperCase() + word.slice(1) : word).join('')
const upper = code => words(code).join('_').toUpperCase()

const files = {
  'app/shared/src/commonMain/kotlin/com/mqttsnet/thinglinks/generated/AppResource.kt': `// ${NOTE}
package com.mqttsnet.thinglinks.generated

/** 平台给“物联网移动端”登记的菜单和按钮 */
public enum class AppResource(public val code: String) {
${resources.map(({ code, name }) => `    /** ${name} */\n    ${upper(code)}("${code}"),`).join('\n')}
}
`,
  'miniprogram/src/core/generated/app-resources.ts': `// ${NOTE}

/** 平台给“物联网移动端”登记的菜单和按钮 */
export const AppResource = {
${resources.map(({ code, name }) => `  /** ${name} */\n  ${camel(code)}: '${code}',`).join('\n')}
} as const

export type AppResource = typeof AppResource[keyof typeof AppResource]
`,
}

const stale = Object.entries(files).filter(([file, content]) => !existsSync(join(ROOT, file)) || readFileSync(join(ROOT, file), 'utf8') !== content)
if (process.argv.includes('--check')) {
  if (stale.length) {
    console.error(`资源编码不是最新，请运行 node scripts/generate-resources.mjs：\n${stale.map(([file]) => `  ${file}`).join('\n')}`)
    process.exit(1)
  }
  console.log(`资源编码是最新的，共 ${resources.length} 个`)
} else {
  for (const [file, content] of stale) {
    mkdirSync(dirname(join(ROOT, file)), { recursive: true })
    writeFileSync(join(ROOT, file), content)
  }
  console.log(`已生成 ${resources.length} 个资源编码，更新 ${stale.length} 个文件`)
}
