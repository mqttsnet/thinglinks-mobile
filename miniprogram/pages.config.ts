import { defineUniPages } from '@uni-helper/vite-plugin-uni-pages'

// 以 @ 开头的值取自 src/theme.json，由 design/ 生成
export default defineUniPages({
  globalStyle: {
    navigationBarTitleText: 'ThingLinks',
    navigationBarBackgroundColor: '@navBackground',
    navigationBarTextStyle: '@navText' as 'black',
    backgroundColor: '@navBackground',
  },
  easycom: {
    autoscan: true,
    custom: {
      '^wd-(.*)': '@wot-ui/ui/components/wd-$1/wd-$1.vue',
      '^(account-scaffold|connection-dot|device-card|device-tile|environment-badge|guide-scaffold|permission-gate|section-title)$': '@/ui/$1/$1.vue',
    },
  },
  tabBar: {
    color: '@tabText',
    selectedColor: '@tabSelected',
    backgroundColor: '@tabBackground',
    borderStyle: '@tabBorder' as 'black',
    list: [
      { pagePath: 'pages/home/index', text: '首页' },
      { pagePath: 'pages/devices/index', text: '设备' },
      { pagePath: 'pages/alarms/index', text: '告警' },
      { pagePath: 'pages/me/index', text: '我的' },
    ],
  },
})
