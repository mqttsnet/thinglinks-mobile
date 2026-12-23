/** 遍历子节点 */
function* children(node) {
  for (const key in node) {
    const value = node[key]
    if (Array.isArray(value)) yield* value.filter(item => item?.type)
    else if (value?.type) yield value
  }
}

const isFunction = node => /Function(?:Expression|Declaration)$/.test(node.type)

/** 解构、默认值里声明的名称 */
function namesOf(pattern) {
  if (!pattern) return []
  switch (pattern.type) {
    case 'Identifier': return [pattern.name]
    case 'ObjectPattern': return pattern.properties.flatMap(item => namesOf(item.value ?? item.argument))
    case 'ArrayPattern': return pattern.elements.flatMap(namesOf)
    case 'AssignmentPattern': return namesOf(pattern.left)
    case 'RestElement': return namesOf(pattern.argument)
    default: return []
  }
}

/** 一个函数里声明的全部名称，不进入里面的函数。不区分代码块，足够判断是不是全局对象 */
function declaredIn(node, names) {
  if (node.type === 'VariableDeclarator') names.push(...namesOf(node.id))
  if (node.type === 'CatchClause') names.push(...namesOf(node.param))
  if (/^Import.*Specifier$/.test(node.type)) names.push(node.local.name)
  if (node.type === 'FunctionDeclaration' || node.type === 'ClassDeclaration') names.push(node.id?.name)
  if (!isFunction(node)) for (const child of children(node)) declaredIn(child, names)
  return names
}

function checksType(node, name) {
  if (node.type === 'UnaryExpression' && node.operator === 'typeof' && node.argument.type === 'Identifier' && node.argument.name === name) return true
  return [...children(node)].some(child => checksType(child, name))
}

/**
 * 找出代码里直接使用的全局对象。先用 typeof 判断过的不算，例如 typeof window !== 'undefined' && window.x。
 * @returns {{ name: string, start: number }[]}
 */
export function freeGlobals(ast) {
  const found = []

  function visit(node, scopes, guards) {
    if (node.type === 'Identifier') {
      const isLocal = scopes.some(scope => scope.has(node.name))
      if (!isLocal && !guards.some(guard => checksType(guard, node.name))) found.push({ name: node.name, start: node.start })
      return
    }
    if (node.type === 'UnaryExpression' && node.operator === 'typeof' && node.argument.type === 'Identifier') return
    if (node.type === 'LabeledStatement') return visit(node.body, scopes, guards)
    if (node.type === 'BreakStatement' || node.type === 'ContinueStatement') return
    if (node.type === 'MemberExpression') {
      visit(node.object, scopes, guards)
      if (node.computed) visit(node.property, scopes, guards)
      return
    }
    if (node.type === 'Property' || node.type === 'MethodDefinition' || node.type === 'PropertyDefinition') {
      if (node.computed) visit(node.key, scopes, guards)
      if (node.value) visit(node.value, scopes, guards)
      return
    }
    if (node.type === 'IfStatement' || node.type === 'ConditionalExpression') guards = [...guards, node.test]
    if (node.type === 'LogicalExpression') guards = [...guards, node.left]
    if (isFunction(node)) {
      const names = [...node.params.flatMap(namesOf), node.id?.name]
      scopes = [...scopes, new Set(declaredIn({ type: 'Body', params: node.params, body: node.body }, names))]
    }
    if (node.type === 'ClassExpression' && node.id) scopes = [...scopes, new Set([node.id.name])]
    for (const child of children(node)) visit(child, scopes, guards)
  }

  visit(ast, [new Set(declaredIn(ast, []))], [])
  return found
}
