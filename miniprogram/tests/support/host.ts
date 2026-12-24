import type { App, Component } from 'vue'
import { createRenderer } from 'vue'
import { h, shallowReactive } from 'vue'
import { LARGE_TEXT } from '@/core/large-text'

/** 只记住结构和文字的界面，用来看组件画出了什么 */
export interface Node { tag: string, text: string, props: Record<string, unknown>, children: Node[], parent?: Node }
const nodeOf = (tag: string, text = ''): Node => ({ tag, text, props: {}, children: [] })
const detach = (node: Node) => { node.parent?.children.splice(node.parent.children.indexOf(node), 1) }

const { createApp } = createRenderer<Node, Node>({
  createElement: tag => nodeOf(tag),
  createText: text => nodeOf('#text', text),
  createComment: () => nodeOf('#comment'),
  setText: (node, text) => { node.text = text },
  setElementText: (node, text) => { node.children = [nodeOf('#text', text)] },
  patchProp: (node, key, _, value) => { node.props[key] = value },
  parentNode: node => node.parent ?? null,
  nextSibling: node => node.parent?.children[node.parent.children.indexOf(node) + 1] ?? null,
  insert(node, parent, anchor) {
    detach(node)
    node.parent = parent
    parent.children.splice(anchor ? parent.children.indexOf(anchor) : parent.children.length, 0, node)
  },
  remove: detach,
})

export const textOf = (node: Node): string => node.tag === '#text' ? node.text : node.children.map(textOf).filter(Boolean).join(' ')
export const findAll = (node: Node, match: (node: Node) => boolean): Node[] => [...(match(node) ? [node] : []), ...node.children.flatMap(child => findAll(child, match))]

const pass: Component = (_, { slots }) => h('box', null, slots.default?.())
const event = { stopPropagation: () => undefined, preventDefault: () => undefined }

/** 画出一个组件。components 里没有写的基础组件只保留内容 */
export function mount(component: Component, props: Record<string, unknown> = {}, { components = {}, slots, large = false, app: installed }: { components?: Record<string, Component>, slots?: Record<string, () => unknown>, large?: boolean, app?: App } = {}) {
  const state = shallowReactive({ ...props })
  const root = nodeOf('root')
  const app = createApp({ render: () => h(component as never, state, slots as never) })
  for (const [name, item] of Object.entries({ 'tl-card': pass, 'tl-loading': () => null, ...components })) app.component(name, item)
  // 登录态、请求库和业务接口从 createTestApp 装好的应用里取
  if (installed) Object.setPrototypeOf(app._context.provides, installed._context.provides)
  app.provide(LARGE_TEXT, { value: large } as never)
  app.mount(root)
  const byRole = (role: string) => findAll(root, node => node.props.role === role)
  return {
    root,
    props: state,
    text: () => textOf(root),
    byRole,
    byClass: (name: string) => findAll(root, node => `${node.props.class ?? ''}`.split(' ').includes(name)),
    fire: (node: Node, name: string, detail: object = {}) => {
      const handler = node.props[name] as ((event: object) => void) | undefined
      if (!handler) throw new Error(`没有监听 ${name}`)
      handler({ ...event, ...detail })
    },
    unmount: () => app.unmount(),
  }
}
