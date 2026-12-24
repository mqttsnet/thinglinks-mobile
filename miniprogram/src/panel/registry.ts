import { log } from '@/core/log'

/** 登记能显示哪些类型的面板组件，对应 iOS 和安卓的 PanelRegistry */
export function createPanelRegistry() {
  const types = new Set<string>()
  return {
    /** 传给 layoutPanel 的 supported */
    types: types as ReadonlySet<string>,
    /** 重复登记时后来的不生效 */
    register(type: string) {
      if (types.has(type)) log.warn('panel', `重复登记：${type}`)
      types.add(type)
    },
  }
}

/**
 * 小程序不支持动态组件，不能在登记时传入组件。
 * 增加一种时：写组件 → 在 panel-widget.vue 里加一行 → 在这里登记，漏了哪一步测试会失败。
 */
export const panelRegistry = createPanelRegistry()
panelRegistry.register('read')
panelRegistry.register('switch')
panelRegistry.register('section')
