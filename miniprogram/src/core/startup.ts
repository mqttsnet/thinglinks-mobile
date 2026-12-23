import { shallowRef } from 'vue'
import { log } from './log'

/** 保存用户同意过的协议版本。只存在本机，和登录态无关，退出登录不清除 */
export interface PrivacyConsentStore { load: () => string | undefined, save: (version: string) => void }

/**
 * - always：不涉及个人信息，启动就执行，例如本机日志
 * - after-consent：第三方组件，或者会读取设备信息的能力，用户同意隐私政策后才执行
 */
export type StartupPhase = 'always' | 'after-consent'

/**
 * 所有启动时要做的事都在这里登记，保证同意隐私政策之前不会初始化第三方。
 * 规则由 contracts/cases/startup.json 约束。
 * @param policyVersion 当前的协议版本，和用户同意过的不同时要重新同意
 */
export function createStartupRegistry(store: PrivacyConsentStore, policyVersion: string) {
  const names = new Set<string>()
  let waiting: { name: string, phase: StartupPhase, run: () => void }[] = []
  let started = false
  /** 用户有没有同意当前版本的协议 */
  const consented = shallowRef(store.load() === policyVersion)

  function runReady() {
    if (!started) return
    for (;;) {
      // 不需要同意的先执行，其他能力出错时才有日志可记
      const task = waiting.find(({ phase }) => phase === 'always') ?? (consented.value ? waiting[0] : undefined)
      if (!task) return
      // 先移除再执行，执行中又登记了别的也不会重复
      waiting = waiting.filter(item => item !== task)
      try {
        task.run()
      }
      catch (error) {
        // 一项失败不能影响启动和其他项
        log.error('startup', `初始化失败：${task.name}`, error)
      }
    }
  }

  return {
    consented,
    /** 已经启动后再登记的，条件满足就立即执行。同一个名称只能登记一次 */
    register(name: string, phase: StartupPhase, run: () => void) {
      if (names.has(name)) return log.warn('startup', `重复登记：${name}`)
      names.add(name)
      waiting.push({ name, phase, run })
      runReady()
    },
    start() {
      started = true
      runReady()
    },
    /** 同意后立即执行等待中的，不用重启 */
    agree() {
      store.save(policyVersion)
      consented.value = true
      runReady()
    },
  }
}
