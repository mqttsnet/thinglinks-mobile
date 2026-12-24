/**
 * 在 Node 里打开构建出来的小程序，像用户一样看文字、点按钮、输入。
 * 只模拟冒烟测试用到的部分：组件的创建和更新、页面跳转、存储、请求、弹窗。
 * 不算样式和布局，也没有权限、扫码等能力，代替不了真机。
 */
import { existsSync, readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'
import vm from 'node:vm'
import { unreadableIn } from './screen-reader.mjs'
import { evaluate, parseTemplate } from './template.mjs'

const DIST = fileURLToPath(new URL('../../dist/build', import.meta.url))
const PATIENCE = 3_000

/** bindtap、catchTap、onTap、bind:tap 都是 tap */
const eventOf = attribute => /^(?:bind|catch|on):?(.+)$/.exec(attribute)?.[1].toLowerCase()
const camelize = name => name.replace(/-(\w)/g, (_, letter) => letter.toUpperCase())
const childrenOf = node => node.children ?? []
const textOf = node => (node.text ?? childrenOf(node).map(textOf).join(' ')).replace(/\s+/g, ' ').trim()
const elementsOf = nodes => nodes.flatMap(node => node.tag ? [node, ...elementsOf(node.children)] : [])

/**
 * @param platform platforms.mjs 里的一项
 * @param options.server server.mjs 创建的模拟服务
 * @param options.link 启动参数里的链接
 * @param options.storage 本机存储，两次打开传同一个就像关掉再打开
 */
export function openMiniProgram(platform, { server, link, storage = new Map() }) {
  const root = resolve(DIST, platform.dir)
  if (!existsSync(root)) throw new Error(`没有找到 ${platform.dir} 的产物，请先运行 pnpm ${platform.command}`)

  const { pages: tabPages, subPackages } = JSON.parse(readFileSync(resolve(root, 'app.json'), 'utf8'))
  const [home] = tabPages
  const toasts = []
  const dialogs = []
  const errors = []
  const copied = []
  /** 走过的页面里读屏读不好的地方 */
  const unreadable = new Set()
  /** 还没有结果的请求 */
  let waiting = 0
  const timers = new Set()
  /** 页面栈，最后一个是正在显示的 */
  let pages = []
  /** 标签页打开以后一直留着 */
  const tabs = new Map()
  let lastPageId = 0

  // ---------- 产物的运行环境。只有 JavaScript 自带的对象，没有 URL、window 等浏览器对象 ----------

  let app
  let registered
  const later = (run, delay, ...args) => {
    const timer = setTimeout(run, delay, ...args)
    timers.add(timer)
    return timer
  }
  const repeat = (run, delay) => {
    const timer = setInterval(run, delay)
    timers.add(timer)
    return timer
  }
  const sandbox = vm.createContext({
    console: { ...console, debug: () => undefined, info: () => undefined, warn: () => undefined, error: (...args) => errors.push(args.join(' ')) },
    setTimeout: later,
    setInterval: repeat,
    clearTimeout,
    clearInterval,
    App: (options) => { app = options },
    Page: (options) => { registered = options },
    Component: (options) => { registered = options },
    getApp: () => app,
    getCurrentPages: () => pages,
    [platform.global]: createApi(),
  })
  sandbox.global = sandbox
  /** 产物要用它自己环境里的对象，外面创建的对象会被当成别的类型 */
  const inside = vm.runInContext('text => JSON.parse(text)', sandbox)
  const copy = value => value === undefined ? undefined : inside(JSON.stringify(value))

  const modules = new Map()
  function load(file) {
    if (!modules.has(file)) {
      const module = { exports: {} }
      modules.set(file, module)
      const run = vm.compileFunction(readFileSync(file, 'utf8'), ['module', 'exports', 'require'], { filename: file, parsingContext: sandbox })
      run(module, module.exports, path => load(resolve(dirname(file), path)))
    }
    return modules.get(file).exports
  }

  // ---------- 平台接口 ----------

  function createApi() {
    const succeed = result => ({ success, complete } = {}) => {
      success?.(result)
      complete?.(result)
    }
    const nothing = () => undefined
    /** 手机的语言是中文 */
    const info = () => ({ language: 'zh_CN' })
    const keyOf = key => platform.storesObjects ? key.key : key
    /** 只能改正在显示的页面 */
    const setTitle = ({ title, success }) => {
      pages[pages.length - 1].title = title
      success?.()
    }
    const navigate = go => (options) => {
      go(options)
      // 跳转完成后才通知，和真机一样不是立刻
      later(() => succeed({})(options), 0)
    }
    return {
      canIUse: name => name !== 'saveFileToDingTalk',
      getSystemInfoSync: info,
      getAppBaseInfo: info,
      getDeviceInfo: () => ({}),
      getWindowInfo: () => ({}),
      getLogManager: () => ({ debug: nothing, info: nothing, warn: nothing, log: nothing }),
      getNetworkType: succeed({ networkType: 'wifi' }),
      onNetworkStatusChange: nothing,
      offNetworkStatusChange: nothing,
      onAppShow: nothing,
      // 支付宝的名称不同
      setNavigationBarTitle: setTitle,
      setNavigationBar: setTitle,
      hideTabBar: nothing,
      showLoading: nothing,
      hideLoading: nothing,
      // 支付宝的文字在 content 里
      setClipboardData(options) {
        copied.push(options.data)
        succeed({})(options)
      },
      setClipboard(options) {
        copied.push(options.text)
        succeed({})(options)
      },
      showToast: ({ title, content }) => { toasts.push(title ?? content) },
      /** 弹窗一律点确定 */
      showModal(options) {
        dialogs.push(options.content)
        succeed({ confirm: true, cancel: false })(options)
      },

      getStorageSync(key) {
        const value = copy(storage.get(keyOf(key)))
        return platform.storesObjects ? { data: value ?? null } : value ?? ''
      },
      setStorageSync: (key, value) => { storage.set(keyOf(key), JSON.parse(JSON.stringify(platform.storesObjects ? key.data : value))) },
      removeStorageSync: (key) => { storage.delete(keyOf(key)) },
      getStorageInfoSync: () => ({ keys: [...storage.keys()] }),

      request({ url, method = 'GET', header, headers, data, success, fail }) {
        let aborted = false
        waiting++
        later(() => {
          waiting--
          if (aborted) return
          try {
            const names = Object.entries(header ?? headers).map(([name, value]) => [name.toLowerCase(), value])
            const { status, body } = server.handle({ url, method, headers: Object.fromEntries(names), body: data })
            success({ statusCode: status, status, data: copy(body) })
          }
          catch (error) {
            errors.push(String(error))
            fail({ errMsg: 'request:fail' })
          }
        }, 0)
        return { abort: () => { aborted = true } }
      },

      navigateTo: navigate(({ url }) => showPages([...pages, openPage(url)])),
      redirectTo: navigate(({ url }) => showPages([...pages.slice(0, -1), openPage(url)])),
      navigateBack: navigate(({ delta = 1 } = {}) => showPages(pages.slice(0, -delta))),
      reLaunch: navigate(({ url }) => {
        tabs.clear()
        showPages([openPage(url)])
      }),
      switchTab: navigate(({ url }) => {
        const route = url.replace(/^\//, '')
        if (!tabs.has(route)) tabs.set(route, openPage(url))
        showPages([tabs.get(route)])
      }),
    }
  }

  function openPage(url) {
    const [route, search = ''] = url.replace(/^\//, '').split('?')
    return create(resolve(root, route), { route, pageId: ++lastPageId, query: copy(Object.fromEntries(new URLSearchParams(search))) })
  }

  /** 换成这一组页面，最后一个是正在显示的。不再需要的页面销毁，标签页一直留着 */
  function showPages(next) {
    const before = pages
    pages = next
    const [hidden, shown] = [before.at(-1), next.at(-1)]
    if (hidden !== shown) hidden?.onHide?.()
    before.filter(page => !next.includes(page) && ![...tabs.values()].includes(page)).forEach(destroy)
    if (hidden !== shown) shown.onShow?.()
  }

  // ---------- 页面和组件 ----------

  const definitions = new Map()
  function definitionOf(file) {
    if (!definitions.has(file)) {
      load(`${file}.js`)
      const { usingComponents = {} } = JSON.parse(readFileSync(`${file}.json`, 'utf8'))
      definitions.set(file, {
        options: registered,
        template: parseTemplate(readFileSync(file + platform.template, 'utf8')),
        components: new Map(Object.entries(usingComponents).map(([tag, path]) => [tag, path.startsWith('/') ? root + path : resolve(dirname(file), path)])),
      })
    }
    return definitions.get(file)
  }

  /** listeners：上级在模板里写的事件，已经找到对应的函数 */
  function create(file, { attrs = {}, listeners = {}, pageId, route, query }) {
    const definition = definitionOf(file)
    const instance = {
      is: file.slice(root.length + 1),
      pageId,
      ...(route && { route }),
      data: {},
      definition,
      listeners,
      /** 模板里的位置 → 子组件 */
      children: new Map(),
      output: [],
      setData(changes, done) {
        for (const [path, value] of Object.entries(changes)) assign(instance.data, path, value)
        if (instance.rendered) render(instance)
        done?.()
      },
      triggerEvent: (name, detail) => Object.entries(instance.listeners).find(([attribute]) => eventOf(attribute) === name.toLowerCase())?.[1]({ type: name, detail }),
    }
    platform.assign(instance, attrs, definition.options, listeners)
    platform.create(instance, definition.options, { isPage: !!route, query, pageId })
    instance.rendered = true
    render(instance)
    platform.ready(instance, definition.options)
    return instance
  }

  function update(instance, attrs, listeners) {
    const { options } = instance.definition
    const before = instance.properties ?? instance.props
    const changed = Object.keys(attrs).filter(name => before[name] !== attrs[name])
    instance.listeners = listeners
    platform.assign(instance, attrs, options, listeners)
    if (changed.length) platform.update(instance, options, changed)
  }

  function destroy(instance) {
    instance.children.forEach(destroy)
    platform.destroy(instance, instance.definition.options)
  }

  /** 按模板重新画一遍，不再出现的子组件销毁。画的途中又改了数据，就画完再来一遍 */
  function render(instance) {
    if (instance.rendering) {
      instance.outdated = true
      return
    }
    instance.rendering = true
    do {
      instance.outdated = false
      renderOnce(instance)
    } while (instance.outdated)
    instance.rendering = false
  }

  function renderOnce(instance) {
    const before = instance.children
    instance.children = new Map()
    instance.output = draw(instance, instance.definition.template, instance.data, '', before)
    for (const [position, child] of before) if (!instance.children.has(position)) destroy(child)
  }

  function draw(instance, nodes, data, position, before) {
    const directive = name => platform.directive + name
    /** 前面的 if、elif 有没有成立 */
    let matched = false
    return nodes.flatMap((node, index) => {
      if (node.text !== undefined) return [{ text: String(evaluate(node.text, data)) }]
      const { attrs } = node
      const list = attrs[directive('for')]
      if (list) {
        const { [directive('for')]: _, ...rest } = attrs
        return Object.values(evaluate(list, data) ?? []).flatMap((item, order) =>
          draw(instance, [{ ...node, attrs: rest }], { ...data, [attrs[directive('for-item')] ?? 'item']: item }, `${position}/${index}:${order}`, before))
      }
      if (directive('if') in attrs) matched = !!evaluate(attrs[directive('if')], data)
      else if (directive('elif') in attrs || directive('else') in attrs) {
        if (matched) return []
        matched = directive('else') in attrs || !!evaluate(attrs[directive('elif')], data)
      }
      else matched = true
      if (!matched) return []
      return [drawElement(instance, node, data, `${position}/${index}`, before)]
    })
  }

  function drawElement(instance, { tag, attrs, children }, data, position, before) {
    if (tag === 'slot') return { slot: evaluate(attrs.name, data) ?? '' }
    const values = {}
    const listeners = {}
    for (const [name, value] of Object.entries(attrs)) {
      const result = evaluate(value, data)
      if (!eventOf(name)) values[camelize(name)] = result
      // 模板里写的是函数的名称，触发时才去找，因为函数可能晚一点才准备好
      else if (result) listeners[name] = event => instance[result](event)
    }
    const element = { tag, attrs: values, listeners, children: draw(instance, children, data, position, before) }
    const file = instance.definition.components.get(tag)
    if (!file) return element
    let component = before.get(position)
    if (component) update(component, values, listeners)
    else component = create(file, { attrs: values, listeners, pageId: instance.pageId })
    instance.children.set(position, component)
    return { ...element, component }
  }

  /** 把子组件和插槽展开，得到用户看到的一整棵树 */
  function expand(nodes, slots = {}) {
    return nodes.flatMap((node) => {
      if (node.slot !== undefined) return slots[node.slot] ?? []
      if (!node.tag) return [node]
      if (!node.component) return [{ ...node, children: expand(node.children, slots) }]
      const passed = {}
      for (const child of node.children) (passed[child.attrs?.slot ?? ''] ??= []).push(...expand([child], slots))
      return expand(node.component.output, passed)
    })
  }

  // ---------- 启动和操作 ----------

  const screen = () => expand(pages[pages.length - 1].output)
  const screenText = () => screen().map(textOf).join(' ').trim()

  function checkReadable() {
    for (const problem of unreadableIn(screen(), listensTo('tap'))) unreadable.add(`${pages.at(-1).route} ${problem}`)
  }

  async function until(find, expected) {
    const deadline = Date.now() + PATIENCE
    for (;;) {
      const found = find()
      if (found) {
        checkReadable()
        return found
      }
      if (Date.now() > deadline) throw new Error(`${platform.name}：等不到${expected}\n正在显示：${pages[pages.length - 1].route}\n${screenText()}\n日志里的错误：${errors.join('\n') || '没有'}`)
      await new Promise(resolve => setTimeout(resolve, 10))
    }
  }

  function fire(element, type, detail = {}) {
    const [, handler] = Object.entries(element.listeners).find(([name]) => eventOf(name) === type)
    handler(copy({ type, detail, target: { dataset: {} }, currentTarget: { dataset: {} } }))
  }
  const listensTo = type => ({ listeners }) => Object.keys(listeners).some(name => eventOf(name) === type)

  const launch = copy({ path: 'pages/home/index', query: link ? { link } : {} })
  load(resolve(root, 'app.js'))
  app.onLaunch(launch)
  app.onShow(launch)
  tabs.set(home, openPage(home))
  showPages([tabs.get(home)])

  return {
    toasts,
    dialogs,
    copied,
    unreadable,
    /** 除了标签页以外的所有页面 */
    routes: subPackages.flatMap(({ root, pages }) => pages.map(page => `${root}/${page}`)),
    /** 直接打开一个页面，等内容加载完，看完再返回 */
    async visit(route, params) {
      showPages([...pages, openPage(`/${route}?${new URLSearchParams(params)}`)])
      let before
      await until(() => {
        const text = screenText()
        const settled = !waiting && text === before && !elementsOf(screen()).some(({ attrs }) => attrs.ariaLabel === '正在加载')
        before = text
        return settled
      }, `${route} 加载完`)
      const text = screenText()
      if (pages.at(-1).route === route) showPages(pages.slice(0, -1))
      return text
    },
    /** 写进日志的错误，正常情况下是空的 */
    errors,
    /** 等到出现这段文字 */
    see: text => until(() => screenText().includes(text), `“${text}”`),
    /** 点文字或读屏名称是 label 的按钮，没有正好相同的就点包含它的 */
    async tap(label) {
      const element = await until(() => {
        const buttons = elementsOf(screen()).filter(listensTo('tap'))
        return buttons.find(item => textOf(item) === label || item.attrs.ariaLabel === label) ?? buttons.find(item => textOf(item).includes(label))
      }, `按钮“${label}”`)
      fire(element, 'tap')
    },
    /** 在读屏名称是 label 的输入框里输入 */
    async type(label, value) {
      const input = await until(() => elementsOf(screen()).find(item => listensTo('input')(item) && item.attrs.ariaLabel === label), `输入框“${label}”`)
      fire(input, 'input', { value })
    },
    /** 等到弹出这段短提示 */
    seeToast: text => until(() => toasts.includes(text), `短提示“${text}”`),
    /** 等导航栏的标题变成这个 */
    seeTitle: text => until(() => pages.at(-1).title === text, `标题“${text}”`),
    /** 底部有哪些标签，从左到右 */
    tabs: () => elementsOf(screen()).filter(({ attrs }) => attrs.role === 'tab').map(textOf),
    close: () => timers.forEach(timer => clearTimeout(timer)),
  }
}

/** 路径写成 a[0].b */
function assign(target, path, value) {
  const keys = path.replace(/\[(\d+)\]/g, '.$1').split('.')
  const last = keys.pop()
  const parent = keys.reduce((node, key) => node[key] ??= {}, target)
  parent[last] = value
}
