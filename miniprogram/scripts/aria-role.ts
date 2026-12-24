import type { SFCTemplateCompileOptions } from 'vue/compiler-sfc'

type NodeTransform = NonNullable<NonNullable<SFCTemplateCompileOptions['compilerOptions']>['nodeTransforms']>[number]

/**
 * 微信的属性名是 aria-role，不认识 role。模板里只写 role，编译时再加一个 aria-role。
 * 名称里带短横线的是自己的组件，role 是它们的参数，不处理
 */
export const ariaRole: NodeTransform = (node) => {
  // 1 是元素；6 是固定的属性，7 是带冒号的
  if (node.type !== 1 || node.tag.includes('-')) return
  const extra = node.props.flatMap((prop) => {
    if (prop.type === 6 && prop.name === 'role') return { ...prop, name: 'aria-role' }
    if (prop.type === 7 && prop.name === 'bind' && prop.arg?.type === 4 && prop.arg.content === 'role') return { ...prop, arg: { ...prop.arg, content: 'aria-role' } }
    // 带 v-if、v-for 的元素会经过两次
    return []
  })
  if (!node.props.some(prop => prop.type === 6 ? prop.name === 'aria-role' : prop.arg?.type === 4 && prop.arg.content === 'aria-role')) node.props.push(...extra)
}
