import { defineConfig } from 'vitest/config'

/** 冒烟测试用构建出来的产物，要先构建，所以和 pnpm test 分开 */
export default defineConfig({
  test: { include: ['tests/smoke/**/*.test.mjs'], testTimeout: 20_000 },
})
