// 检查 iOS、安卓、小程序的版本号和应用名称是否一致。改版本号时三处一起改：
//   node scripts/check-version.mjs
import { readFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = join(dirname(fileURLToPath(import.meta.url)), '..')

const SOURCES = {
  版本号: {
    'app/iosApp/Config/App.xcconfig': /^MARKETING_VERSION = (\S+)$/m,
    'app/androidApp/build.gradle.kts': /versionName = "([^"]+)"/,
    'miniprogram/package.json': /"version": "([^"]+)"/,
  },
  应用名称: {
    'app/iosApp/Config/Prod.xcconfig': /^INFOPLIST_KEY_CFBundleDisplayName = (.+)$/m,
    'app/androidApp/src/main/res/values/strings.xml': /<string name="app_name"[^>]*>([^<]+)<\/string>/,
    'miniprogram/manifest.config.ts': /'?name'?: '([^']+)'/,
  },
}

const found = Object.entries(SOURCES).map(([title, files]) => [title, Object.entries(files).map(([file, pattern]) => [file, pattern.exec(readFileSync(join(root, file), 'utf8'))?.[1]?.trim()])])
const problems = found.filter(([, values]) => values.some(([, value]) => !value || value !== values[0][1]))
if (problems.length) {
  for (const [title, values] of problems) console.error(`三端的${title}不一致：\n${values.map(([file, value]) => `  ${value ?? '没有找到'}  ${file}`).join('\n')}`)
  process.exit(1)
}
console.log(`三端一致：${found.map(([title, values]) => `${title} ${values[0][1]}`).join('，')}`)
