import { readdirSync, readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { loadEnv } from 'vite'
import { environmentOf } from '../src/core/environment'

const REQUIRED = {
  VITE_BASE_URL: '服务地址',
  VITE_CLIENT_ID: '客户端标识',
}
/** 只有正式环境必须有，其他环境点击时提示“协议尚未配置” */
const AGREEMENTS = {
  VITE_TERMS_URL: '用户协议地址',
  VITE_PRIVACY_URL: '隐私政策地址',
}

/** 检查配置，返回全部问题，一次说清楚 */
export function problemsOf(code: string, values: Record<string, string | undefined>): string[] {
  if (code === 'dev') return []
  const file = `env/.env.${code}.local`
  const needed = { ...REQUIRED, ...(code === 'prod' ? AGREEMENTS : {}) }
  return Object.entries(needed).flatMap(([key, name]) => {
    const value = values[key]?.trim()
    if (!value) return [`缺少${name}，请在 ${file} 里填写 ${key}`]
    if (code === 'prod' && key.endsWith('_URL') && !value.startsWith('https://')) return [`${name}必须是 https，请修改 ${file} 里的 ${key}`]
    return []
  })
}

/** 系统弹窗只接受具体的颜色值，不能用 CSS 变量，所以打包时从生成的样式里取。前面是浅色，后面是深色 */
export function dangerColors() {
  const tokens = readFileSync(new URL('../src/design/generated/tokens.css', import.meta.url), 'utf8')
  return Array.from(tokens.matchAll(/--tl-color-danger-text: (#\w+)/g), ([, color]) => color).join(',')
}

/** 有哪些图标。平台可以给菜单选图标，所以每一个都要打进包里 */
export const iconNames = () => readdirSync(new URL('../src/design/generated/icons', import.meta.url)).map(file => file.replace('.svg', ''))

/** 用 TL_ENV 选环境，不写是 dev。配置不完整时直接报错，不打出连不上服务的包 */
export function loadBuildEnv() {
  const code = environmentOf(process.env.TL_ENV || 'dev')
  const values = loadEnv(code, fileURLToPath(new URL('../env', import.meta.url)), ['VITE_', 'TL_'])
  const problems = problemsOf(code, values)
  if (problems.length) throw new Error(`${code} 环境的配置不完整：\n${problems.map(item => `- ${item}`).join('\n')}`)

  const { version } = JSON.parse(readFileSync(new URL('../package.json', import.meta.url), 'utf8')) as { version: string }
  return { ...values, VITE_ENV: code, VITE_APP_VERSION: version, VITE_DANGER_COLORS: dangerColors(), VITE_ICONS: iconNames().join() } as Record<string, string>
}
