/**
 * 三个平台不一样的地方：全局对象、模板的写法、组件怎么创建和更新。
 * instance 是一个页面或组件，由 mini-program.mjs 创建；options 是产物传给 Component 或 Page 的内容。
 */

let nodeId = 0

/** 微信和抖音：属性放在 properties，页面也是用 Component 登记的 */
const propertyStyle = {
  create(instance, options, { isPage, query, pageId }) {
    // 抖音靠这两个编号找上下级，页面固定是 0
    Object.assign(instance, options.methods, { __nodeId__: isPage ? 0 : ++nodeId, __webviewId__: pageId })
    options.created?.call(instance)
    options.lifetimes.created?.call(instance)
    options.lifetimes.attached.call(instance)
    if (isPage) instance.onLoad(query)
  },
  assign: (instance, attrs) => { instance.properties = attrs },
  /** 监听属性变化，微信写在 observers，抖音写在属性自己的 observer */
  update(instance, options, changed) {
    for (const name of changed) (options.observers?.[name] ?? options.properties[name]?.observer)?.call(instance, instance.properties[name])
  },
  ready: (instance, options) => options.lifetimes.ready.call(instance),
  destroy: (instance, options) => options.lifetimes.detached.call(instance),
}

/** 支付宝：属性放在 props，事件是属性里的函数，页面用 Page 登记 */
const propsStyle = {
  create(instance, options, { isPage, query }) {
    Object.assign(instance, isPage ? options : options.methods)
    if (isPage) instance.onLoad(query)
    else options.onInit.call(instance)
  },
  assign(instance, attrs, options, listeners) {
    const handlers = Object.fromEntries(Object.entries(listeners).map(([name, handler]) => [name, detail => handler(detail)]))
    instance.props = { ...options.props, ...attrs, ...handlers }
  },
  update: (instance, options) => options.deriveDataFromProps.call(instance, instance.props),
  ready: (instance, options) => (options.didMount ?? options.onReady).call(instance),
  destroy: (instance, options) => (options.didUnmount ?? options.onUnload).call(instance),
}

export const PLATFORMS = [
  { name: '微信', command: 'build:weixin', dir: 'mp-weixin', global: 'wx', directive: 'wx:', template: '.wxml', ...propertyStyle },
  // 存取数据时参数是对象，读到的内容在 data 里
  { name: '支付宝', command: 'build:alipay', dir: 'mp-alipay', global: 'my', directive: 'a:', template: '.axml', storesObjects: true, ...propsStyle },
  { name: '抖音', command: 'build:douyin', dir: 'mp-toutiao', global: 'tt', directive: 'tt:', template: '.ttml', ...propertyStyle },
]
