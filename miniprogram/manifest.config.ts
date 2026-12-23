import { defineManifestConfig } from '@uni-helper/vite-plugin-uni-manifest'
import { loadEnv } from 'vite'

const env = loadEnv(process.env.NODE_ENV ?? 'development', 'env', 'TL_')

export default defineManifestConfig({
  'name': 'ThingLinks',
  'appid': '',
  'versionName': '0.1.0',
  'versionCode': '1',
  'vueVersion': '3',
  'h5': { darkmode: true, themeLocation: 'theme.json' },
  'mp-weixin': { appid: env.TL_WEIXIN_APPID ?? '', usingComponents: true, setting: { urlCheck: true }, darkmode: true, themeLocation: 'theme.json' },
  'mp-alipay': { usingComponents: true, styleIsolation: 'shared', darkmode: true, themeLocation: 'theme.json' },
  'mp-toutiao': { appid: env.TL_DOUYIN_APPID ?? '', usingComponents: true },
})
