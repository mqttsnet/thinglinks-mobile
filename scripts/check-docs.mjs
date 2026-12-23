// 检查所有 Markdown 里的本地链接、图片和锚点是否存在。
//   node scripts/check-docs.mjs
import { execFileSync } from 'node:child_process'
import { existsSync, readFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..')
const files = execFileSync('git', ['ls-files', '--cached', '--others', '--exclude-standard', '*.md'], { cwd: ROOT, encoding: 'utf8' })
  .split('\n').filter(file => file && existsSync(join(ROOT, file)))

/** 代码块里的内容不是链接 */
const read = file => readFileSync(join(ROOT, file), 'utf8').replaceAll(/^```[\s\S]*?^```/gm, '')
/** 与 GitHub 生成锚点的规则一致：转小写，去掉标点，空格换成短横线 */
const anchors = file => new Set([...read(file).matchAll(/^#{1,6} +(.+)$/gm)].map(([, title]) =>
  title.trim().toLowerCase().replaceAll(/[^\p{L}\p{N}\s_-]/gu, '').replaceAll(' ', '-')))

const problems = []
for (const file of files) {
  const text = read(file)
  const targets = [...text.matchAll(/\]\(([^)\s]+)\)/g), ...text.matchAll(/(?:href|src)="([^"]+)"/g)].map(match => match[1])
  for (const target of targets) {
    if (/^[a-z]+:/i.test(target)) continue
    const [path, anchor] = target.split('#')
    const resolved = path ? join(dirname(file), decodeURIComponent(path)) : file
    if (!existsSync(join(ROOT, resolved))) problems.push(`${file}：${target} 不存在`)
    else if (anchor && resolved.endsWith('.md') && !anchors(resolved).has(decodeURIComponent(anchor))) problems.push(`${file}：${target} 没有这个标题`)
  }
}
if (problems.length) {
  console.error(`文档链接有问题：\n${problems.map(problem => `  ${problem}`).join('\n')}`)
  process.exit(1)
}
console.log(`文档链接正常，共检查 ${files.length} 个文件`)
