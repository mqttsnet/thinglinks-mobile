// 由 licenses/README.md 生成 App 和小程序里“开源许可”页面的内容，各端只有自己用到的组件。
//   node scripts/generate-licenses.mjs           重新生成
//   node scripts/generate-licenses.mjs --check   只检查是否最新，有差异时退出码为 1
import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = join(dirname(fileURLToPath(import.meta.url)), '..')
const readme = readFileSync(join(root, 'licenses/README.md'), 'utf8')

function rowsOf(heading) {
  const section = readme.split(`\n## ${heading}`)[1]?.split('\n## ')[0]
  if (!section) throw new Error(`licenses/README.md 里没有“${heading}”`)
  return section.split('\n').filter(line => line.startsWith('| [')).map(line => line.split('|').slice(1, -1).map(cell => cell.trim()))
}

/** MIT 和 BSD 要求附上版权声明，写在“版权声明”一节，每行一个组件 */
const notices = new Map([...readme.matchAll(/^- (.+?) — (Copyright .+)$/gm)].map(([, name, text]) => [name, text]))

function componentOf(link, version, license) {
  const [, label, url, rest] = /^\[(.+?)\]\((.+?)\)(.*)$/.exec(link)
  const name = `${label}${rest}`
  const copyright = notices.get(name)
  if (license !== 'Apache-2.0' && !copyright) throw new Error(`${name} 是 ${license}，请在“版权声明”里加一行`)
  return { name, version, license, url, ...(copyright && { copyright }) }
}

const app = rowsOf('Included in the iOS and Android apps').map(([link, version, platform, license]) => ({ platform, component: componentOf(link, version, license) }))
const on = platform => app.filter(item => item.platform.includes(platform)).map(({ component }) => component)

function contentOf(components) {
  const names = [...new Set(components.map(({ license }) => license))].sort()
  const texts = Object.fromEntries(names.map(name => [name, readFileSync(join(root, `licenses/texts/${name}.txt`), 'utf8').trim()]))
  return `${JSON.stringify({ components, texts }, null, 2)}\n`
}

const files = {
  'app/iosApp/Resources/licenses.json': contentOf(on('iOS')),
  'app/androidApp/src/main/res/raw/licenses.json': contentOf(on('Android')),
  'miniprogram/src/pages-account/licenses/licenses.json': contentOf(rowsOf('Included in the mini programs').map(([link, version, license]) => componentOf(link, version, license))),
}

const stale = Object.entries(files).filter(([file, content]) => !existsSync(join(root, file)) || readFileSync(join(root, file), 'utf8') !== content)
if (process.argv.includes('--check')) {
  if (stale.length) {
    console.error(`开源许可不是最新，请运行 node scripts/generate-licenses.mjs：\n${stale.map(([file]) => `  ${file}`).join('\n')}`)
    process.exit(1)
  }
  console.log('开源许可是最新的')
}
else {
  for (const [file, content] of stale) {
    mkdirSync(dirname(join(root, file)), { recursive: true })
    writeFileSync(join(root, file), content)
  }
  console.log(`已生成开源许可，更新 ${stale.length} 个文件`)
}
