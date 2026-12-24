/** 自动查读屏的问题：读不出名称、读不出状态。读的顺序和真机上的效果查不了 */

const isTrue = value => value === true || value === 'true'
const isKnown = value => value === true || value === false || value === 'true' || value === 'false'

/** 不朗读的内容去掉 */
const heard = nodes => nodes.filter(({ attrs }) => !isTrue(attrs?.ariaHidden))
/** 读屏把这个元素读成什么 */
const nameOf = ({ text, attrs, children }) => (text ?? (attrs.ariaLabel || heard(children).map(nameOf).join(' '))).trim()

/** 必须能读出状态的 */
const STATES = { radio: 'ariaChecked', switch: 'ariaChecked', tab: 'ariaSelected' }
/** 系统自己会读成按钮和输入框的 */
const NATIVE = ['button', 'input', 'textarea', 'slider']

/**
 * @param nodes 展开以后的一整棵树
 * @param isTappable 有没有监听点击
 * @returns 每个问题一句话，没有问题时是空的
 */
export function unreadableIn(nodes, isTappable) {
  return heard(nodes).flatMap((node) => {
    if (!node.tag) return []
    const { tag, attrs, children } = node
    const { role } = attrs
    const name = nameOf(node)
    const where = `<${tag} class="${attrs.class ?? ''}">`
    return [
      // 不能点的时候没有按下的效果
      isTappable(node) && attrs.hoverClass !== 'none' && !role && !NATIVE.includes(tag) && `能点，但是没有 role：${name || where}`,
      (role || isTappable(node) || NATIVE.includes(tag)) && !name && `没有名称：${role ?? tag} ${where}`,
      // 微信的属性名不同
      role && attrs.ariaRole !== role && `没有 aria-role：${name}`,
      STATES[role] && !isKnown(attrs[STATES[role]]) && `读不出选没选中：${name}`,
      ...unreadableIn(children, isTappable),
    ].filter(Boolean)
  })
}
