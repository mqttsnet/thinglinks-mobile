/** 打包时选定，运行中不能切换。名称和构建模式一致 */
const ENVIRONMENTS = ['dev', 'test', 'prod'] as const
export type AppEnvironment = typeof ENVIRONMENTS[number]

/** 名称写错时直接报错，不能悄悄当成其他环境 */
export function environmentOf(code: string | undefined): AppEnvironment {
  const found = ENVIRONMENTS.find(item => item === code)
  if (!found) throw new Error(`没有这个环境：${code}`)
  return found
}

/** 界面上要不要标出环境，避免把测试版当成正式版 */
export const isEnvironmentVisible = (environment: AppEnvironment) => environment !== 'prod'
