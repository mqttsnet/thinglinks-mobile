import { log } from '@/core/log'

/** 服务端给出的版本要求。低于 minimum 就必须更新，没有要求时不填 */
export interface VersionPolicy { latest: string, minimum?: string | null, notes?: string | null }

/** 从哪里取版本要求。服务端还没有接口，先留着 */
export type VersionSource = () => Promise<VersionPolicy>

/** 记住用户跳过的版本 */
export interface SkippedVersionStore { load: () => string | undefined, save: (version: string) => void }

export type UpdateAdvice = 'none' | 'optional' | 'required'
export interface Update { advice: Exclude<UpdateAdvice, 'none'>, policy: VersionPolicy }

const TIMEOUT = 5_000

/** 1.10.0-beta.1 只看前面的数字，不是数字时返回 undefined */
function numbersOf(version: string) {
  const parts = version.trim().split(/[-+]/)[0]!.split('.')
  return parts.every(part => /^\d+$/.test(part)) ? parts.map(Number) : undefined
}

function isOlder(a: number[], b: number[]) {
  const index = Array.from({ length: Math.max(a.length, b.length) }, (_, i) => i).find(i => (a[i] ?? 0) !== (b[i] ?? 0))
  return index !== undefined && (a[index] ?? 0) < (b[index] ?? 0)
}

/** 规则由 contracts/cases/version-check.json 约束 */
export function adviseUpdate(current: string, { latest, minimum }: VersionPolicy, skipped: string | undefined): UpdateAdvice {
  const now = numbersOf(current)
  const lowest = minimum ? numbersOf(minimum) : undefined
  const newest = numbersOf(latest)
  if (now && lowest && isOlder(now, lowest)) return 'required'
  return now && newest && isOlder(now, newest) && latest !== skipped ? 'optional' : 'none'
}

/** 对应共享逻辑的 VersionChecker。没有 source 时不检查 */
export function createVersionChecker({ current, source, skipped }: { current: string, source?: VersionSource, skipped: SkippedVersionStore }) {
  return {
    /** 需要提醒时返回内容。查不到、超时、内容看不懂都返回 undefined，不影响启动 */
    async check(): Promise<Update | undefined> {
      if (!source) return undefined
      let timer: ReturnType<typeof setTimeout> | undefined
      try {
        const policy = await Promise.race([source(), new Promise<undefined>((resolve) => { timer = setTimeout(() => resolve(undefined), TIMEOUT) })])
        const advice = policy ? adviseUpdate(current, policy, skipped.load()) : 'none'
        return policy && advice !== 'none' ? { advice, policy } : undefined
      }
      catch (error) {
        log.info('version', '没有取得版本要求', error)
        return undefined
      }
      finally {
        clearTimeout(timer)
      }
    },

    /** 这个版本不再提醒。必须更新的不能跳过 */
    skip({ advice, policy }: Update) {
      if (advice === 'optional') skipped.save(policy.latest)
    },
  }
}
