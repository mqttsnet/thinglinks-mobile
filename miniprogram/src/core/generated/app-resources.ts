// 由 scripts/generate-resources.mjs 生成，不要手改

/** 平台给“物联网移动端”登记的菜单和按钮 */
export const AppResource = {
  /** 首页 */
  home: 'mobile:home',
  /** 设备 */
  device: 'mobile:device',
  /** 控制设备 */
  deviceControl: 'mobile:device:control',
  /** 历史曲线 */
  deviceHistory: 'mobile:device:history',
  /** 命令记录 */
  deviceCommand: 'mobile:device:command',
  /** 自定义面板 */
  devicePanel: 'mobile:device:panel',
  /** 空间 */
  space: 'mobile:space',
  /** 创建空间 */
  spaceAdd: 'mobile:space:add',
  /** 管理空间和房间 */
  spaceEdit: 'mobile:space:edit',
  /** 添加设备（绑定码） */
  spaceClaim: 'mobile:space:claim',
  /** 绑定企业设备 */
  spaceBind: 'mobile:space:bind',
  /** 移除设备 */
  spaceUnbind: 'mobile:space:unbind',
  /** 邀请和管理成员 */
  spaceMember: 'mobile:space:member',
  /** 告警 */
  alarm: 'mobile:alarm',
  /** 处理告警 */
  alarmHandle: 'mobile:alarm:handle',
} as const

export type AppResource = typeof AppResource[keyof typeof AppResource]

/** App 自带页面的菜单。name 是登记时的名称，place 是放在标签栏还是“我的”里 */
export const APP_MENUS: readonly { code: AppResource, name: string, place: 'tab' | 'entry' }[] = [
  { code: 'mobile:home', name: '首页', place: 'tab' },
  { code: 'mobile:device', name: '设备', place: 'tab' },
  { code: 'mobile:space', name: '空间', place: 'entry' },
  { code: 'mobile:alarm', name: '告警', place: 'tab' },
]

/** “物联网移动端”在平台里的编号，由平台的初始数据固定 */
export const APPLICATION_ID = '524352044412200328'
