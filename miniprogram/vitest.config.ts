import { fileURLToPath } from 'node:url'
import { defineConfig } from 'vitest/config'
import { abortController } from './scripts/abort-controller'
import { dangerColors, iconNames } from './scripts/build-env'
import { compileVue } from './scripts/compile-vue'

export default defineConfig({
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } },
  plugins: [abortController(), compileVue()],
  test: {
    include: ['tests/**/*.test.ts'],
    env: { VITE_ENV: 'dev', VITE_APP_VERSION: '0.1.0', VITE_BASE_URL: 'http://127.0.0.1', VITE_DANGER_COLORS: dangerColors(), VITE_ICONS: iconNames().join() },
    // 依赖默认不经过插件，不写在这里就测不到打包时注入的内容
    server: { deps: { inline: [/@tanstack/] } },
  },
})
