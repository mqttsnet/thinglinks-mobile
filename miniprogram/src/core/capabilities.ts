/** 调用系统能力的结果，页面只处理这四种，不判断平台。failed 的 message 可以直接展示给用户 */
export type CapabilityResult<T> =
  | { type: 'success', value: T }
  | { type: 'cancelled' }
  | { type: 'unsupported' }
  | { type: 'failed', message: string }

// 每项能力的 available 是 false 时，页面不显示入口。需要权限的能力在实现里申请，页面不单独申请

export interface ShareContent { title: string, description?: string, url?: string }

export interface WechatService {
  readonly available: boolean
  /** 返回一次性的授权码，交给服务端换取身份 */
  authorize: () => Promise<CapabilityResult<string>>
  share: (content: ShareContent) => Promise<CapabilityResult<void>>
}

export interface BluetoothDevice { id: string, name?: string }

/** 一条可以读写的蓝牙连接，内容是十六进制文字 */
export interface BluetoothConnection {
  read: (service: string, characteristic: string) => Promise<string>
  write: (service: string, characteristic: string, value: string) => Promise<void>
  close: () => void
}

export interface BluetoothService {
  readonly available: boolean
  /** 只找提供这些服务的设备，每找到一台调用一次 onFound，直到 stopScan */
  scan: (serviceIds: string[], onFound: (device: BluetoothDevice) => void) => Promise<CapabilityResult<void>>
  stopScan: () => void
  connect: (id: string) => Promise<CapabilityResult<BluetoothConnection>>
}

export interface MapService {
  readonly available: boolean
  /** 打开地图查看位置。经纬度用国内地图通用的 GCJ-02 坐标 */
  open: (latitude: number, longitude: number, name: string) => Promise<CapabilityResult<void>>
}

export interface MediaService {
  readonly available: boolean
  play: (url: string) => Promise<CapabilityResult<void>>
  /** 返回本机文件的路径 */
  capture: () => Promise<CapabilityResult<string>>
}

/** 正在进行的录音。stop 返回本机文件的路径 */
export interface VoiceRecording { stop: () => Promise<CapabilityResult<string>> }

export interface VoiceService {
  readonly available: boolean
  record: () => Promise<CapabilityResult<VoiceRecording>>
  /** 边说边返回识别出的文字，说完后返回 */
  recognize: (onText: (text: string) => void) => Promise<CapabilityResult<void>>
}

export interface PlatformCapabilities {
  wechat: WechatService
  bluetooth: BluetoothService
  map: MapService
  media: MediaService
  voice: VoiceService
}

const unsupported = async () => ({ type: 'unsupported' }) as const

/** 还没有接入的能力用空实现，明确返回不支持 */
export const UNSUPPORTED: PlatformCapabilities = {
  wechat: { available: false, authorize: unsupported, share: unsupported },
  bluetooth: { available: false, scan: unsupported, stopScan: () => undefined, connect: unsupported },
  map: { available: false, open: unsupported },
  media: { available: false, play: unsupported, capture: unsupported },
  voice: { available: false, record: unsupported, recognize: unsupported },
}
