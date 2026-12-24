/** 读小程序的模板。只支持构建产物里出现的写法 */

const TAG = /<(\/?)([\w-]+)((?:\s+[\w:-]+(?:="[^"]*")?)*)\s*(\/?)>|([^<]+)/g
const ATTRIBUTE = /([\w:-]+)(?:="([^"]*)")?/g

/** @returns 顶层的节点，每个是 { text } 或 { tag, attrs, children } */
export function parseTemplate(source) {
  const root = { children: [] }
  const stack = [root]
  for (const [, closing, tag, attributes, selfClosing, text] of source.matchAll(TAG)) {
    const parent = stack[stack.length - 1]
    if (text !== undefined) {
      parent.children.push({ text })
    }
    else if (closing) {
      stack.pop()
    }
    else {
      const node = { tag, attrs: Object.fromEntries(Array.from(attributes.matchAll(ATTRIBUTE), ([, name, value = true]) => [name, value])), children: [] }
      parent.children.push(node)
      if (!selfClosing) stack.push(node)
    }
  }
  return root.children
}

const compiled = new Map()

function run(expression, data) {
  if (!compiled.has(expression)) compiled.set(expression, new Function('data', `with (data) { return (${expression}) }`))
  // 模板里没有的变量是 undefined，不报错
  return compiled.get(expression)(new Proxy(data, { has: () => true, get: (target, name) => name === Symbol.unscopables ? undefined : target[name] }))
}

/** 算出属性或文字的值。整段是一个 {{ }} 时保留原来的类型，否则拼成文字 */
export function evaluate(value, data) {
  if (typeof value !== 'string') return value
  const parts = value.split(/\{\{(.*?)\}\}/)
  if (parts.length === 3 && !parts[0] && !parts[2]) return run(parts[1], data)
  return parts.map((part, index) => index % 2 ? run(part, data) ?? '' : part).join('')
}
