import { defineManifestConfig } from '@uni-helper/vite-plugin-uni-manifest'
import { loadBuildEnv } from './scripts/build-env'

const env = loadBuildEnv()

// 各平台的权限声明写在这里，用到哪个才加哪个，对照表见 src/platform/permission.ts
export default defineManifestConfig({
  'name': 'ThingLinks',
  'appid': '',
  'versionName': env.VITE_APP_VERSION,
  'versionCode': '1',
  'vueVersion': '3',
  'h5': { darkmode: true, themeLocation: 'theme.json' },
  // usePrivacyCheck：调用涉及隐私的接口前，由平台弹窗询问用户。微信的写法多了下划线
  'mp-weixin': { appid: env.TL_WEIXIN_APPID ?? '', usingComponents: true, setting: { urlCheck: true }, darkmode: true, themeLocation: 'theme.json', __usePrivacyCheck__: true },
  'mp-alipay': { usingComponents: true, styleIsolation: 'shared', darkmode: true, themeLocation: 'theme.json', usePrivacyCheck: true },
  'mp-toutiao': { appid: env.TL_DOUYIN_APPID ?? '', usingComponents: true, usePrivacyCheck: true },
})
