import { defineUniPages } from '@uni-helper/vite-plugin-uni-pages'

// 以 @ 开头的值取自 src/theme.json，由 design/ 生成
export default defineUniPages({
  globalStyle: {
    // 标题跟着语言变，由 usePageTitle 设置。写在这里会先闪一下中文
    navigationBarTitleText: '',
    navigationBarBackgroundColor: '@navBackground',
    navigationBarTextStyle: '@navText' as 'black',
    backgroundColor: '@navBackground',
  },
  easycom: {
    autoscan: true,
    custom: {
      '^(account-scaffold|choice-row|connection-dot|device-card|device-tile|dict-picker|dict-tag|empty-card|environment-badge|guide-scaffold|info-row|load-state-view|permission-gate|screen-scaffold|section-title|tip-card)$': '@/ui/$1/$1.vue',
    },
  },
  // 只用来说明哪些是标签页。标签栏由 components/tl-tab-bar 画，不认识 custom 的低版本才会看到这里的文字
  tabBar: {
    'custom': true,
    'mp-alipay': { customize: true },
    'color': '@tabText',
    'selectedColor': '@tabSelected',
    'backgroundColor': '@tabBackground',
    'borderStyle': '@tabBorder' as 'black',
    'list': [
      { pagePath: 'pages/home/index', text: '首页' },
      { pagePath: 'pages/devices/index', text: '设备' },
      { pagePath: 'pages/alarms/index', text: '告警' },
      { pagePath: 'pages/me/index', text: '我的' },
    ],
  },
})
