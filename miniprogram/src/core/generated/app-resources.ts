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
  /** 固件升级 */
  deviceOta: 'mobile:device:ota',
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
  /** 自动化 */
  automation: 'mobile:automation',
  /** 执行场景 */
  automationRun: 'mobile:automation:run',
  /** 新建和修改 */
  automationEdit: 'mobile:automation:edit',
  /** 视频 */
  video: 'mobile:video',
  /** 云台和对讲 */
  videoControl: 'mobile:video:control',
  /** 小联 */
  assistant: 'mobile:assistant',
  /** 语音和视频通话 */
  assistantCall: 'mobile:assistant:call',
  /** 让小联控制设备 */
  assistantControl: 'mobile:assistant:control',
  /** 我的 */
  mine: 'mobile:mine',
} as const

export type AppResource = typeof AppResource[keyof typeof AppResource]
