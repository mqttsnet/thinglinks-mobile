export type ConnectStatus = 'unconnected' | 'online' | 'offline' | 'unknown'

/** 服务端以后新增取值时返回 unknown，旧版不会出错 */
export function connectStatusOf(value: number | null | undefined): ConnectStatus {
  return (['unconnected', 'online', 'offline'] as const)[value ?? -1] ?? 'unknown'
}
