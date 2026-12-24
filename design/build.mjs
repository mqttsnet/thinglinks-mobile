// 由 design/ 下的变量、图标和插图，生成 iOS、安卓、小程序三端资源。
//   node build.mjs           重新生成
//   node build.mjs --check   只检查生成物是否最新，有差异时退出码为 1
import { existsSync, mkdirSync, readFileSync, readdirSync, rmSync, statSync, writeFileSync } from 'node:fs'
import { dirname, join, relative } from 'node:path'
import { fileURLToPath } from 'node:url'
import svgToDrawable from 'svg2vectordrawable'
import { optimize } from 'svgo'

const DESIGN = dirname(fileURLToPath(import.meta.url))
const ROOT = join(DESIGN, '..')
const IOS = 'app/iosApp/DesignSystem/Sources/Generated'
const ANDROID = 'app/android/core/designsystem/src/main'
const ANDROID_PACKAGE = 'com.mqttsnet.thinglinks.designsystem.generated'
const ANDROID_KOTLIN = `${ANDROID}/kotlin/${ANDROID_PACKAGE.replaceAll('.', '/')}`
const MINI = 'miniprogram/src/design/generated'
/** 整个目录都是生成物，多出来的文件视为过期 */
const OWNED = [IOS, ANDROID_KOTLIN, `${ANDROID}/res/drawable`, `${ANDROID}/res/drawable-nodpi`, MINI]
const NOTE = '由 design/build.mjs 生成，不要手改'

const pascal = name => name.split('-').map(part => part[0].toUpperCase() + part.slice(1)).join('')
const camel = name => pascal(name).replace(/^./, first => first.toLowerCase())
const readTokens = name => JSON.parse(readFileSync(join(DESIGN, 'tokens', `${name}.json`), 'utf8'))

export function validateIcon(name, svg) {
  if (!/^[a-z][a-z0-9]*(-[a-z0-9]+)*$/.test(name)) return '文件名只能用小写英文和短横线'
  if (!svg.includes('viewBox="0 0 24 24"')) return '画布必须是 24×24'
  if (/#[0-9a-f]{3,8}\b|rgba?\(/i.test(svg)) return '颜色只能用 currentColor'
  if (/<(image|style|text|filter|linearGradient|radialGradient)\b/i.test(svg)) return '不能包含位图、样式、文字、滤镜或渐变'
  return undefined
}

/** 转换工具若把颜色写成透明，图标在安卓上会直接消失 */
export function assertOpaque(name, drawable) {
  const colors = [...drawable.matchAll(/(?:fillColor|strokeColor)="#([0-9A-Fa-f]+)"/g)].map(match => match[1])
  if (!colors.length || colors.some(color => color.length === 8 && !color.toUpperCase().startsWith('FF'))) throw new Error(`图标 ${name} 的安卓产物没有不透明的颜色`)
}

const NUMBER = '-?(?:\\d+\\.?\\d*|\\.\\d+)'
/** 圆弧的两个标志可以和后面的数字连着写，例如 0 01.5 */
const ARC = new RegExp([NUMBER, NUMBER, NUMBER, '[01]', '[01]', NUMBER, NUMBER].map(part => `(${part})`).join('[ ,]*'), 'g')
const PARAMETERS = { M: 2, L: 2, H: 1, V: 1, C: 6, S: 4, Q: 4, T: 2, A: 7, Z: 0 }

/** 安卓 8 算错 z 之后相对移动的起点，图形会错位。改成绝对坐标，形状不变 */
export function absoluteMoves(path) {
  let [x, y, startX, startY, closed] = [0, 0, 0, 0, false]
  return path.replaceAll(/([a-z])([^a-z]*)/gi, (text, command, body) => {
    const type = command.toUpperCase()
    const isRelative = command !== type
    if (!(type in PARAMETERS)) throw new Error(`不认识的路径：${path}`)
    const values = (type === 'A' ? [...body.matchAll(ARC)].flatMap(match => match.slice(1)) : body.match(new RegExp(NUMBER, 'g')) ?? []).map(Number)
    for (let index = 0; index < values.length; index += PARAMETERS[type]) {
      const end = values.slice(index, index + PARAMETERS[type])
      if (type !== 'V') x = (isRelative ? x : 0) + end.at(type === 'H' ? -1 : -2)
      if (type !== 'H') y = (isRelative ? y : 0) + end.at(-1)
      if (type === 'M' && index === 0) [startX, startY] = [x, y]
    }
    if (type === 'Z') [x, y] = [startX, startY]
    const isMisplaced = closed && command === 'm'
    closed = type === 'Z'
    if (!isMisplaced) return text
    const rest = values.slice(2)
    return `M${[startX, startY].map(value => +value.toFixed(3)).join(' ')}${rest.length ? `l${rest.join(' ')}` : ''}`
  })
}

const toDrawable = async svg => (await svgToDrawable(svg)).replaceAll(/pathData="([^"]*)"/g, (_, path) => `pathData="${absoluteMoves(path)}"`)

/** 插图里能用的 class。颜色取设计变量，所以深色模式不用另画一套 */
const ILLUSTRATION_STYLES = {
  card: { fill: 'surfaceCard' },
  brand: { fill: 'brandFill' },
  soft: { fill: 'brandSoft' },
  mid: { fill: 'illustrationMid' },
  accent: { fill: 'accent' },
  track: { fill: 'surfaceTrack' },
  wash: { fill: 'brand', opacity: 0.08 },
  shadow: { fill: 'textPrimary', opacity: 0.07 },
  outline: { stroke: 'brand', width: 2 },
  'line': { stroke: 'brand', width: 2 },
  'line-mid': { stroke: 'illustrationMid', width: 2 },
  'line-white': { stroke: 'brandOn', width: 2.6 },
  'icon': { stroke: 'brand', width: 1.75 },
  'icon-white': { stroke: 'brandOn', width: 1.75 },
}

export function validateIllustration(name, svg) {
  if (!/^[a-z][a-z0-9]*(-[a-z0-9]+)*$/.test(name)) return '文件名只能用小写英文和短横线'
  if (!/viewBox="0 0 \d+ \d+"/.test(svg)) return '画布必须从 0 0 开始'
  if (/<(image|style|text|filter|linearGradient|radialGradient)\b/i.test(svg)) return '不能包含位图、样式、文字、滤镜或渐变'
  if (/\b(fill|stroke|style|stroke-dasharray)=/i.test(svg)) return '颜色和线条只能用 class 指定；安卓不支持虚线，要画成一段段的线'
  const unknown = [...svg.matchAll(/class="([^"]*)"/g)].flatMap(match => match[1].split(' ')).find(item => !(item in ILLUSTRATION_STYLES))
  if (unknown !== undefined) return `没有这个 class：${unknown}`
  if (/<(rect|circle|ellipse|path)(?![^>]*class=)/.test(svg)) return '每个图形都要写 class'
  return undefined
}

/** @param colorOf 由变量名得到颜色值 */
function paint(svg, colorOf) {
  return svg.replaceAll(/class="([^"]*)"/g, (_, classes) => {
    const styles = classes.split(' ').map(item => ILLUSTRATION_STYLES[item])
    const fill = styles.find(style => style.fill)
    const stroke = styles.find(style => style.stroke)
    return [
      `fill="${fill ? colorOf(fill.fill) : 'none'}"`,
      fill?.opacity && `fill-opacity="${fill.opacity}"`,
      stroke && `stroke="${colorOf(stroke.stroke)}" stroke-width="${stroke.width}" stroke-linecap="round" stroke-linejoin="round"`,
    ].filter(Boolean).join(' ')
  })
}

const snake = name => name.replaceAll(/[A-Z]/g, letter => `_${letter.toLowerCase()}`)

function flatten(group, path = []) {
  return Object.entries(group).flatMap(([key, value]) =>
    Array.isArray(value) || typeof value !== 'object' ? [{ path: [...path, key], value }] : flatten(value, [...path, key]))
}

export async function generate() {
  const files = new Map()
  const icons = readdirSync(join(DESIGN, 'icons')).filter(file => file.endsWith('.svg')).map(file => file.slice(0, -4)).sort()
  const catalogInfo = { info: { author: 'thinglinks', version: 1 } }
  files.set(`${IOS}/Icons.xcassets/Contents.json`, `${JSON.stringify(catalogInfo, null, 2)}\n`)
  for (const name of icons) {
    const source = readFileSync(join(DESIGN, 'icons', `${name}.svg`), 'utf8')
    const problem = validateIcon(name, source)
    if (problem) throw new Error(`图标 ${name}：${problem}`)
    const svg = optimize(source, { plugins: ['preset-default'] }).data
    // 六位颜色：八位颜色的透明度位置在各工具里不一致
    const black = svg.replaceAll('currentColor', '#000000')
    const drawable = await toDrawable(black)
    assertOpaque(name, drawable)
    files.set(`${IOS}/Icons.xcassets/${name}.imageset/${name}.svg`, `${black}\n`)
    files.set(`${IOS}/Icons.xcassets/${name}.imageset/Contents.json`, `${JSON.stringify({
      images: [{ filename: `${name}.svg`, idiom: 'universal' }],
      ...catalogInfo,
      properties: { 'preserves-vector-representation': true, 'template-rendering-intent': 'template' },
    }, null, 2)}\n`)
    files.set(`${ANDROID}/res/drawable/ic_${name.replaceAll('-', '_')}.xml`, `<!-- ${NOTE} -->\n${drawable.trim()}\n`)
    files.set(`${MINI}/icons/${name}.svg`, `${svg}\n`)
  }

  const colors = flatten(readTokens('color')).map(({ path, value: [light, dark] }) => ({ name: camel(path.filter(part => part !== 'default').join('-')), css: path.filter(part => part !== 'default').join('-'), light, dark }))
  const sizes = flatten(readTokens('size')).map(({ path, value }) => ({ name: camel(path.join('-')), css: path.join('-'), value }))
  const springs = Object.entries(readTokens('motion')).map(([name, spring]) => ({ name, ...spring, stiffness: Math.round((2 * Math.PI / spring.response) ** 2) }))
  const hex = color => color.slice(1).toUpperCase()

  const illustrations = readdirSync(join(DESIGN, 'illustrations')).filter(file => file.endsWith('.svg')).map(file => file.slice(0, -4)).sort()
  const used = [...new Set(Object.values(ILLUSTRATION_STYLES).map(style => style.fill ?? style.stroke))].sort()
  // 转换工具只认颜色值，先用占位颜色，再换成会跟随深色模式的颜色资源
  const placeholder = name => `#${(0xA1B200 + used.indexOf(name)).toString(16).toUpperCase()}`
  const backgrounds = { light: [], dark: [] }
  files.set(`${IOS}/Illustrations.xcassets/Contents.json`, `${JSON.stringify(catalogInfo, null, 2)}\n`)
  for (const name of illustrations) {
    const source = readFileSync(join(DESIGN, 'illustrations', `${name}.svg`), 'utf8')
    const problem = validateIllustration(name, source)
    if (problem) throw new Error(`插图 ${name}：${problem}`)
    const imageset = `${IOS}/Illustrations.xcassets/${name}.imageset`
    for (const key of ['light', 'dark']) {
      const svg = optimize(paint(source, token => colors.find(item => item.name === token)[key]), { plugins: ['preset-default'] }).data
      files.set(`${imageset}/${name}-${key}.svg`, `${svg}\n`)
      backgrounds[key].push(`.tl-illustration-${name} { background-image: url("data:image/svg+xml,${encodeURIComponent(svg)}"); }`)
    }
    files.set(`${imageset}/Contents.json`, `${JSON.stringify({
      images: [
        { filename: `${name}-light.svg`, idiom: 'universal' },
        { appearances: [{ appearance: 'luminosity', value: 'dark' }], filename: `${name}-dark.svg`, idiom: 'universal' },
      ],
      ...catalogInfo,
      properties: { 'preserves-vector-representation': true },
    }, null, 2)}\n`)
    // 转换工具把透明度合进了颜色值，颜色资源要用单独的透明度属性
    const drawable = (await toDrawable(paint(source, placeholder))).replaceAll(/android:(fill|stroke)Color="#([0-9A-F]{2})?(A1B2[0-9A-F]{2})"/gi, (_, part, alpha, value) =>
      `android:${part}Color="@color/tl_${snake(used[Number.parseInt(value, 16) - 0xA1B200])}"${alpha && alpha.toUpperCase() !== 'FF' ? ` android:${part}Alpha="${(Number.parseInt(alpha, 16) / 255).toFixed(2)}"` : ''}`)
    const raw = drawable.match(/#[0-9A-F]{6,8}/i)
    if (raw) throw new Error(`插图 ${name} 的安卓产物里有没替换的颜色 ${raw[0]}`)
    files.set(`${ANDROID}/res/drawable/illustration_${name.replaceAll('-', '_')}.xml`, `<!-- ${NOTE} -->\n${drawable.trim()}\n`)
  }
  const colorResources = key => `<!-- ${NOTE}，只给插图用，界面用 TLTheme.colors -->\n<resources>\n${used.map(name => `    <color name="tl_${snake(name)}">${colors.find(item => item.name === name)[key].toUpperCase()}</color>`).join('\n')}\n</resources>\n`
  files.set(`${ANDROID}/res/values/illustration_colors.xml`, colorResources('light'))
  files.set(`${ANDROID}/res/values-night/illustration_colors.xml`, colorResources('dark'))
  // 标志只取形状，颜色由 logo 变量决定
  const logo = readFileSync(join(DESIGN, 'brand', 'logo-mark.png'))
  const logoWidth = logo.readUInt32BE(16)
  const logoHeight = logo.readUInt32BE(20)
  files.set(`${IOS}/Illustrations.xcassets/logo.imageset/logo.png`, logo)
  files.set(`${IOS}/Illustrations.xcassets/logo.imageset/Contents.json`, `${JSON.stringify({
    images: [{ filename: 'logo.png', idiom: 'universal' }],
    ...catalogInfo,
    properties: { 'template-rendering-intent': 'template' },
  }, null, 2)}\n`)
  files.set(`${ANDROID}/res/drawable-nodpi/tl_logo.png`, logo)
  files.set(`${MINI}/logo.css`, `/* ${NOTE} */
.tl-logo {
  aspect-ratio: ${logoWidth} / ${logoHeight};
  background-color: var(--tl-color-logo);
  -webkit-mask: url("data:image/png;base64,${logo.toString('base64')}") center / contain no-repeat;
}
`)
  files.set(`${IOS}/TLIllustration.swift`, `// ${NOTE}
import SwiftUI

public enum TLIllustration: String, CaseIterable, Sendable {
${illustrations.map(name => `    case ${camel(name)} = "${name}"`).join('\n')}

    /// 装饰图，读屏时跳过
    public var image: Image { Image(decorative: rawValue, bundle: .module) }
}
`)
  files.set(`${ANDROID_KOTLIN}/TLIllustrations.kt`, `// ${NOTE}
package ${ANDROID_PACKAGE}

import com.mqttsnet.thinglinks.designsystem.R

object TLIllustrations {
${illustrations.map(name => `    val ${pascal(name)} = R.drawable.illustration_${name.replaceAll('-', '_')}`).join('\n')}
}
`)
  files.set(`${MINI}/illustrations.css`, `/* ${NOTE} */
${backgrounds.light.join('\n')}

/* 抖音的系统导航栏和标签栏不支持深色，保持浅色 */
/* #ifndef MP-TOUTIAO */
@media (prefers-color-scheme: dark) {
${backgrounds.dark.map(line => `  ${line}`).join('\n')}
}
/* #endif */
`)

  files.set(`${IOS}/TLIcon.swift`, `// ${NOTE}
import SwiftUI

public enum TLIcon: String, CaseIterable, Sendable {
${icons.map(name => `    case ${camel(name)} = "${name}"`).join('\n')}

    public var image: Image { Image(rawValue, bundle: .module) }
}
`)
  files.set(`${IOS}/TLTokens.swift`, `// ${NOTE}
import SwiftUI
import UIKit

public extension Color {
${colors.map(color => `    static let ${color.name} = Color(light: 0x${hex(color.light)}, dark: 0x${hex(color.dark)})`).join('\n')}

    private init(light: Int, dark: Int) {
        self.init(uiColor: UIColor { traits in
            let rgb = traits.userInterfaceStyle == .dark ? dark : light
            return UIColor(red: CGFloat(rgb >> 16 & 0xFF) / 255, green: CGFloat(rgb >> 8 & 0xFF) / 255, blue: CGFloat(rgb & 0xFF) / 255, alpha: 1)
        })
    }
}

public enum TLSize {
${sizes.map(size => `    public static let ${size.name}: CGFloat = ${size.value}`).join('\n')}
}

public enum TLMotion {
${springs.map(spring => `    public static let ${spring.name} = Animation.spring(response: ${spring.response}, dampingFraction: ${spring.damping})`).join('\n')}
}
`)
  // 系统控件（标签栏选中项、光标、开关）取这个颜色
  const accent = colors.find(item => item.name === 'brand')
  const catalogColor = value => ({ 'color-space': 'srgb', 'components': { red: `0x${hex(value).slice(0, 2)}`, green: `0x${hex(value).slice(2, 4)}`, blue: `0x${hex(value).slice(4, 6)}`, alpha: '1.000' } })
  files.set('app/iosApp/Resources/Assets.xcassets/AccentColor.colorset/Contents.json', `${JSON.stringify({
    colors: [
      { idiom: 'universal', color: catalogColor(accent.light) },
      { idiom: 'universal', appearances: [{ appearance: 'luminosity', value: 'dark' }], color: catalogColor(accent.dark) },
    ],
    ...catalogInfo,
  }, null, 2)}\n`)
  files.set(`${ANDROID_KOTLIN}/TLIcons.kt`, `// ${NOTE}
package ${ANDROID_PACKAGE}

import com.mqttsnet.thinglinks.designsystem.R

object TLIcons {
${icons.map(name => `    val ${pascal(name)} = R.drawable.ic_${name.replaceAll('-', '_')}`).join('\n')}

    /** 名称来自配置、编译时不知道用哪个时，在这里查 */
    val byName = mapOf(
${icons.map(name => `        "${name}" to ${pascal(name)},`).join('\n')}
    )
}
`)
  const palette = (name, key) => `internal val ${name} = TLColors(\n${colors.map(color => `    ${color.name} = Color(0xFF${hex(color[key])}),`).join('\n')}\n)`
  files.set(`${ANDROID_KOTLIN}/TLTokens.kt`, `// ${NOTE}
package ${ANDROID_PACKAGE}

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class TLColors(
${colors.map(color => `    val ${color.name}: Color,`).join('\n')}
)

${palette('LightColors', 'light')}

${palette('DarkColors', 'dark')}

object TLSize {
${sizes.map(size => `    val ${size.name} = ${size.value}.dp`).join('\n')}
}

/** 弹簧参数，与 iOS 的 response / dampingFraction 等价 */
object TLMotion {
${springs.map(spring => `    const val ${spring.name}Damping = ${spring.damping}f\n    const val ${spring.name}Stiffness = ${spring.stiffness}f`).join('\n')}
}
`)
  const cssColors = key => colors.map(color => `  --tl-color-${color.css}: ${color[key]};`).join('\n')
  files.set(`${MINI}/tokens.css`, `/* ${NOTE} */
page {
${cssColors('light')}
${sizes.map(size => `  --tl-${size.css}: ${size.value * 2}rpx;`).join('\n')}
}

/* 抖音的系统导航栏和标签栏不支持深色，保持浅色，避免页面半黑半白 */
/* #ifndef MP-TOUTIAO */
@media (prefers-color-scheme: dark) {
  page {
${cssColors('dark').replaceAll(/^/gm, '  ')}
  }
}
/* #endif */
`)
  const color = (name, key) => colors.find(item => item.name === name)[key]
  const theme = key => ({ navBackground: color('surfacePage', key), navText: key === 'light' ? 'black' : 'white', tabBackground: color('surfaceCard', key), tabText: color('textSecondary', key), tabSelected: color('brand', key), tabBorder: key === 'light' ? 'white' : 'black' })
  files.set('miniprogram/src/theme.json', `${JSON.stringify({ light: theme('light'), dark: theme('dark') }, null, 2)}\n`)
  return files
}

function existing(folder) {
  const path = join(ROOT, folder)
  if (!existsSync(path)) return []
  return readdirSync(path, { recursive: true }).map(file => join(folder, file)).filter(file => statSync(join(ROOT, file)).isFile() && !file.endsWith('.DS_Store'))
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  const files = await generate()
  const stale = OWNED.flatMap(existing).filter(file => !files.has(file))
  if (process.argv.includes('--check')) {
    const changed = [...files].filter(([file, content]) => !existsSync(join(ROOT, file)) || !readFileSync(join(ROOT, file)).equals(Buffer.from(content))).map(([file]) => file)
    if (changed.length || stale.length) {
      console.error(`生成物不是最新，请运行 pnpm build：\n${[...changed, ...stale].map(file => `  ${relative('', file)}`).join('\n')}`)
      process.exit(1)
    }
    console.log(`生成物是最新的，共 ${files.size} 个文件`)
  } else {
    stale.forEach(file => rmSync(join(ROOT, file)))
    for (const [file, content] of files) {
      mkdirSync(dirname(join(ROOT, file)), { recursive: true })
      writeFileSync(join(ROOT, file), content)
    }
    console.log(`已生成 ${files.size} 个文件${stale.length ? `，清理 ${stale.length} 个过期文件` : ''}`)
  }
}
