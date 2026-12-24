import type { CommandState, SendCommand } from './context'
import { onScopeDispose, reactive } from 'vue'
import { log } from '@/core/log'

/**
 * 记住每个组件最近一次命令的状态。
 * @param timeout 多久没有回应算超时，单位毫秒。超时后才到的结果不再理会，以设备上报的为准
 */
export function usePanelCommands(send: SendCommand, timeout: () => number) {
  /** 组件编号 → 状态 */
  const states = reactive(new Map<string, CommandState>())
  const timers = new Map<string, ReturnType<typeof setTimeout>>()

  async function run(id: string, command: string, parameters: Record<string, string>) {
    if (states.get(id) === 'waiting') return
    states.set(id, 'waiting')
    const timer = setTimeout(() => finish('timeout'), timeout())
    timers.set(id, timer)

    function finish(state: CommandState) {
      if (timers.get(id) !== timer) return
      clearTimeout(timer)
      timers.delete(id)
      states.set(id, state)
    }

    try {
      await send(command, parameters)
      finish('success')
    }
    catch (error) {
      log.warn('panel', `执行失败：${command}`, error)
      finish('failed')
    }
  }

  /** 设备上报了新的值，上一次的结果不用再显示 */
  function reported(id: string) {
    if (states.get(id) !== 'waiting') states.delete(id)
  }

  onScopeDispose(() => {
    timers.forEach(clearTimeout)
    timers.clear()
  })

  return { states, run, reported }
}
