import type { MapService } from '@/core/capabilities'
import { UNSUPPORTED } from '@/core/capabilities'
import { resultOf } from './capability-result'
import { loginProvider } from './login'

/** 三家小程序都自带地图，查看位置不需要定位权限。H5 要另外申请地图密钥，不提供 */
export const createMapService = (): MapService => loginProvider()
  ? {
      available: true,
      open: (latitude, longitude, name) => resultOf('打开地图', () => new Promise<void>((resolve, reject) => {
        // 支付宝要求名称和地址都有
        uni.openLocation({ latitude, longitude, name, address: name, success: () => resolve(), fail: reject })
      })),
    }
  : UNSUPPORTED.map
