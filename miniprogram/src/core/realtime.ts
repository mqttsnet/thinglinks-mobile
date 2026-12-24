import type { Session } from './api-client'
import { ref, watch } from 'vue'
import { log } from './log'

export interface RealtimeMessage { topic: string, content: string }

/** 一条已经连上的连接 */
export interface RealtimeSocket {
  subscribe: (topic: string) => void | Promise<void>
  unsubscribe: (topic: string) => void | Promise<void>
  close: () => void
}

/** 怎么连接，WebSocket 或 MQTT 都实现它。连不上时 reject；连上以后断开时调用 onClose */
export interface RealtimeTransport {
  connect: (session: Session, events: { onMessage: (message: RealtimeMessage) => void, onClose: (reason?: unknown) => void }) => Promise<RealtimeSocket>
}

/**
 * - unsupported：没有配置实时通道，页面用定时查询
 * - idle：没有登录、没有企业，或者小程序在后台
 * - waiting：断开了，等一会儿自动重连
 */
export type RealtimeState = 'unsupported' | 'idle' | 'connecting' | 'connected' | 'waiting'

const DELAYS = [1, 2, 5, 10, 30]

/** 越连不上等得越久，最多 30 秒。规则由 contracts/cases/reconnect-delay.json 约束 */
export const reconnectDelay = (failures: number) => DELAYS[Math.min(failures, DELAYS.length - 1)]!

/** 实时数据，对应共享逻辑的 RealtimeChannel。断线后自动重连并恢复订阅，切换企业和退出登录时断开 */
export function createRealtimeChannel(session: () => Session | undefined, transport?: RealtimeTransport) {
  /** 不是 connected 时，页面要继续定时查询 */
  const state = ref<RealtimeState>(transport ? 'idle' : 'unsupported')
  /** 每个主题有哪些页面在看 */
  const topics = new Map<string, Set<(content: string) => void>>()
  let socket: RealtimeSocket | undefined

  function emit({ topic, content }: RealtimeMessage) {
    for (const listener of [...topics.get(topic) ?? []]) {
      try {
        listener(content)
      }
      catch (error) {
        // 一个页面出错不能影响其他页面
        log.error('realtime', '处理消息失败', error)
      }
    }
  }

  /** 一直保持连接，直到调用返回的函数 */
  function keepConnected({ connect }: RealtimeTransport) {
    let stopped = false
    let failures = 0
    let timer: ReturnType<typeof setTimeout> | undefined

    async function open() {
      const current = session()
      if (!current) return
      state.value = 'connecting'
      let closed = false
      const onClose = (reason?: unknown) => {
        if (closed || stopped) return
        closed = true
        socket = undefined
        log.info('realtime', '连接断开', reason)
        state.value = 'waiting'
        timer = setTimeout(open, reconnectDelay(failures++) * 1_000)
      }
      try {
        const opened = await connect(current, { onMessage: message => stopped || emit(message), onClose })
        if (stopped || closed) return opened.close()
        failures = 0
        socket = opened
        state.value = 'connected'
        await Promise.all([...topics.keys()].map(topic => opened.subscribe(topic)))
      }
      catch (error) {
        socket?.close()
        onClose(error)
      }
    }

    open()
    return () => {
      stopped = true
      clearTimeout(timer)
      socket?.close()
      socket = undefined
    }
  }

  return {
    state,

    /** 返回取消订阅的函数。没有配置实时通道时不会收到内容 */
    subscribe(topic: string, listener: (content: string) => void) {
      const listeners = topics.get(topic) ?? new Set()
      topics.set(topic, listeners.add(listener))
      if (listeners.size === 1) Promise.resolve(socket?.subscribe(topic)).catch(error => log.warn('realtime', '订阅失败', error))
      return () => {
        if (!listeners.delete(listener) || listeners.size) return
        topics.delete(topic)
        Promise.resolve(socket?.unsubscribe(topic)).catch(error => log.warn('realtime', '取消订阅失败', error))
      }
    },

    /** 小程序在前台时运行，返回停止的函数，退到后台时调用 */
    run() {
      if (!transport) return () => undefined
      let disconnect: (() => void) | undefined
      // 刷新令牌不用重连，只看企业有没有变
      const unwatch = watch(() => session()?.tenantId, (tenantId) => {
        disconnect?.()
        state.value = 'idle'
        disconnect = tenantId ? keepConnected(transport) : undefined
      }, { immediate: true, flush: 'sync' })
      return () => {
        unwatch()
        disconnect?.()
        state.value = 'idle'
      }
    },
  }
}
