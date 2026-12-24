import type { CommandState, SendCommand } from './context'
import { onScopeDispose, reactive } from 'vue'
import { log } from '@/core/log'

/**
 * 一个面板里正在执行的命令。同一条命令没有结果之前不能重复下发，绑定同一个属性的组件一起显示等待。
 * @param timeout 多久没有回应算超时，单位毫秒。超时不代表没有执行，后来以设备上报的为准
 */
export function usePanelCommands(send: SendCommand, timeout: () => number) {
  /** 命令 → 状态 */
  const states = reactive(new Map<string, CommandState>())
  const timers = new Map<string, ReturnType<typeof setTimeout>>()

  async function run(command: string, parameters: Record<string, string>) {
    if (states.get(command) === 'waiting') return
    states.set(command, 'waiting')
    const timer = setTimeout(() => finish('timeout'), timeout())
    timers.set(command, timer)

    /** 先到的算数。超时以后才到的结果，不能算到下一次头上 */
    function finish(state: CommandState) {
      if (timers.get(command) !== timer) return
      clearTimeout(timer)
      timers.delete(command)
      states.set(command, state)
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

  /** 设备上报了这些属性的新值，之前的失败和超时不用再提示 */
  function reported(commands: string[]) {
    for (const command of commands) if (states.get(command) !== 'waiting') states.delete(command)
  }

  onScopeDispose(() => {
    timers.forEach(clearTimeout)
    timers.clear()
  })

  return { states, run, reported }
}
