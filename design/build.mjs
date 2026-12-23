// 由 design/ 下的变量和图标，生成 iOS、安卓、小程序三端资源。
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
const OWNED = [IOS, ANDROID_KOTLIN, `${ANDROID}/res/drawable`, MINI]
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
    const drawable = await svgToDrawable(black)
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
    const changed = [...files].filter(([file, content]) => !existsSync(join(ROOT, file)) || readFileSync(join(ROOT, file), 'utf8') !== content).map(([file]) => file)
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
