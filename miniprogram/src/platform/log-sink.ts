import type { LogSink } from '@/core/log'

/** 默认写到控制台。微信另外写一份到本机日志，用户在反馈页提交时可以一起带上 */
export function createLogSink(): LogSink {
  // #ifdef MP-WEIXIN
  // 1 表示不自动记录 wx 接口的调用。自动记录的内容没有经过脱敏
  const manager = wx.getLogManager({ level: 1 })
  // #endif
  return (level, tag, message) => {
    console[level](`[${tag}] ${message}`)
    // #ifdef MP-WEIXIN
    // 它没有 error 级别
    manager[level === 'error' ? 'warn' : level](`[${tag}] ${message}`)
    // #endif
  }
}
