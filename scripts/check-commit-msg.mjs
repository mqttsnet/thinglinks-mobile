// 检查提交信息格式：类型(范围): 说明。规则见 docs/CONVENTIONS.md 第 10 节。
//   node scripts/check-commit-msg.mjs <提交信息文件>
//   node scripts/check-commit-msg.mjs --range <起点>..<终点>
import { execFileSync } from 'node:child_process'
import { readFileSync } from 'node:fs'

const TYPES = ['feat', 'fix', 'perf', 'style', 'docs', 'test', 'refactor', 'build', 'ci', 'chore', 'revert']
const PATTERN = new RegExp(`^(${TYPES.join('|')})(\\([a-z][a-z0-9-]*\\))?!?: \\S.{0,99}$`)

const [first, range] = process.argv.slice(2)
const subjects = first === '--range'
  ? execFileSync('git', ['log', '--no-merges', '--format=%s', range], { encoding: 'utf8' }).split('\n').filter(Boolean)
  : [readFileSync(first, 'utf8').split('\n')[0]]

const invalid = subjects.filter(subject => !PATTERN.test(subject) && !/^(Merge|Revert) /.test(subject))
if (invalid.length) {
  console.error(`提交信息格式不对：\n${invalid.map(subject => `  ${subject}`).join('\n')}\n\n应为 “类型(范围): 说明”，例如 feat(device): 支持命令超时提示\n可用类型：${TYPES.join('、')}`)
  process.exit(1)
}
