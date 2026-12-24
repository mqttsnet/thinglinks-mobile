// 由 locales/strings.json 生成三端文案。用法：
//   node scripts/generate-locales.mjs          生成
//   node scripts/generate-locales.mjs --check  检查生成物是不是最新的，以及有没有没用到的键
import { execFileSync } from 'node:child_process'
import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = join(dirname(fileURLToPath(import.meta.url)), '..')
/** 表里的语言 → 各端的写法。第一个是默认语言，系统语言不在这里时用它 */
const LANGUAGES = { zh: { ios: 'zh-Hans', android: 'values', mp: 'zh-Hans' }, en: { ios: 'en', android: 'values-en', mp: 'en' } }
const PLATFORMS = ['ios', 'android', 'mp']
/** iOS 的设计组件包是单独的，它用到的文案要另外生成一份 */
const IOS_DESIGN = ['state.', 'codeField.', 'common.cancel', 'common.close', 'common.confirm', 'common.leave', 'open.discard']
/** 系统弹窗里的用途说明，写进 Info.plist 的翻译 */
const IOS_PLIST = { 'permission.camera.usage': 'NSCameraUsageDescription' }

const table = JSON.parse(readFileSync(join(root, 'locales/strings.json'), 'utf8'))
const names = Object.keys(table)
const problems = []

/** `{0}` 是文字，`{0:d}` 是整数 */
const argumentsOf = text => [...text.matchAll(/\{(\d)(:d)?\}/g)].map(([, index, number]) => `${index}${number ?? ''}`).sort()
const snake = key => key.replace(/[A-Z]/g, letter => `_${letter.toLowerCase()}`).replaceAll('.', '_')

for (const [key, entry] of Object.entries(table)) {
  if (!/^[a-z]\w*(?:\.[a-z]\w*)*$/i.test(key)) problems.push(`${key}：键名只能用字母、数字和点`)
  for (const language of Object.keys(LANGUAGES)) {
    const text = entry[language]
    if (!text || text !== text.trim()) problems.push(`${key}：缺少 ${language}，或者前后有空格`)
    else if (argumentsOf(text).join() !== argumentsOf(entry.zh ?? '').join()) problems.push(`${key}：${language} 的参数和中文不一致`)
  }
  if (/[\u4E00-\u9FFF]/.test(entry.en ?? '')) problems.push(`${key}：英文里有中文`)
  if (entry.on?.some(platform => !PLATFORMS.includes(platform))) problems.push(`${key}：on 只能是 ${PLATFORMS.join('、')}`)
}
if (names.join() !== [...names].sort().join()) problems.push('键要按字母顺序排列')
report()

const keysOn = platform => names.filter(key => !table[key].on || table[key].on.includes(platform))
const files = new Map()

/** iOS 的键带参数类型，例如 `room.actions %@` */
const iosKey = key => [key, ...argumentsOf(table[key].zh).map(item => item.endsWith(':d') ? '%lld' : '%@')].join(' ')
function iosText(text) {
  const count = argumentsOf(text).length
  if (!count) return text
  return text.replaceAll('%', '%%').replace(/\{(\d)(:d)?\}/g, (_, index, number) => `%${count > 1 ? `${Number(index) + 1}$` : ''}${number ? 'lld' : '@'}`)
}
function iosCatalog(keys, nameOf) {
  const strings = Object.fromEntries(keys.map(key => [nameOf(key), {
    extractionState: 'manual',
    localizations: Object.fromEntries(Object.entries(LANGUAGES).map(([language, { ios }]) => [ios, { stringUnit: { state: 'translated', value: iosText(table[key][language]) } }])),
  }]))
  return `${JSON.stringify({ sourceLanguage: LANGUAGES.zh.ios, strings, version: '1.0' }, null, 2)}\n`
}
const isDesign = key => IOS_DESIGN.some(prefix => key.startsWith(prefix))
const onIos = keysOn('ios')
files.set('app/iosApp/Resources/Localizable.xcstrings', iosCatalog(onIos.filter(key => !IOS_PLIST[key]), iosKey))
files.set('app/iosApp/DesignSystem/Sources/Resources/Localizable.xcstrings', iosCatalog(onIos.filter(isDesign), iosKey))
files.set('app/iosApp/Resources/InfoPlist.xcstrings', iosCatalog(onIos.filter(key => IOS_PLIST[key]), key => IOS_PLIST[key]))

function androidText(text) {
  const formatted = argumentsOf(text).length ? text.replaceAll('%', '%%').replace(/\{(\d)(:d)?\}/g, (_, index, number) => `%${Number(index) + 1}$${number ? 'd' : 's'}`) : text
  return formatted.replaceAll('\\', '\\\\').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('\n', '\\n').replace(/['"]/g, '\\$&').replace(/^[@?]/, '\\$&')
}
for (const [language, { android }] of Object.entries(LANGUAGES)) {
  const lines = keysOn('android').map(key => `    <string name="${snake(key)}">${androidText(table[key][language])}</string>`)
  files.set(`app/android/core/strings/src/main/res/${android}/strings.xml`, `<?xml version="1.0" encoding="utf-8"?>\n<!-- 由 scripts/generate-locales.mjs 生成，不要手改 -->\n<resources>\n${lines.join('\n')}\n</resources>\n`)
}

for (const [language, { mp }] of Object.entries(LANGUAGES)) {
  const texts = Object.fromEntries(keysOn('mp').map(key => [key, table[key][language].replace(/\{(\d):d\}/g, '{$1}')]))
  files.set(`miniprogram/src/locales/${mp}.json`, `${JSON.stringify(texts, null, 2)}\n`)
}

const isCheck = process.argv.includes('--check')
if (isCheck) {
  for (const [file, content] of files) {
    if (!existsSync(join(root, file)) || readFileSync(join(root, file), 'utf8') !== content) problems.push(`${file} 不是最新的，请运行 node scripts/generate-locales.mjs`)
  }
  problems.push(...findUnused())
  report()
}
else {
  for (const [file, content] of files) {
    mkdirSync(dirname(join(root, file)), { recursive: true })
    writeFileSync(join(root, file), content)
  }
}
console.log(`文案${isCheck ? '是最新的' : '已生成'}，共 ${names.length} 条，${Object.keys(LANGUAGES).length} 种语言`)

function report() {
  if (!problems.length) return
  console.error(problems.join('\n'))
  process.exit(1)
}

/** 每个键在它所在的端都要用到，不然就是忘了删 */
function findUnused() {
  const sources = (...patterns) => execFileSync('git', ['ls-files', '-co', '--exclude-standard', ...patterns], { cwd: root, encoding: 'utf8' })
    .split('\n')
    .filter(file => file && existsSync(join(root, file)))
    .map(file => readFileSync(join(root, file), 'utf8'))
    .join('\n')
  const swift = sources('app/iosApp/*.swift')
  const kotlin = sources('app/android/*.kt', 'app/android/*.xml', 'app/androidApp/*.kt', 'app/androidApp/*.xml')
  const web = sources('miniprogram/src/*.ts', 'miniprogram/src/*.vue')
  const androidNames = new Set([...kotlin.matchAll(/(?:R\.string\.|@string\/)(\w+)/g)].map(([, name]) => name))
  // 小程序会拼接键名，例如 `panel.command.${state}`
  const prefixes = [...web.matchAll(/`([a-z][\w.]*\.)\$\{/gi)].map(([, prefix]) => prefix)
  const isUsed = {
    ios: key => IOS_PLIST[key] || swift.includes(`"${key}"`) || swift.includes(`"${key} \\(`),
    android: key => androidNames.has(snake(key)),
    mp: key => web.includes(`'${key}'`) || prefixes.some(prefix => key.startsWith(prefix)),
  }
  return PLATFORMS.flatMap(platform => keysOn(platform)
    .filter(key => !isUsed[platform](key))
    .map(key => `${key}：${platform} 没有用到。不需要就删掉，或者用 on 写明只给哪几端`))
}
