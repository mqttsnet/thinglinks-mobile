import { fileURLToPath } from 'node:url'
import uniPlugin from '@dcloudio/vite-plugin-uni'
import UniManifest from '@uni-helper/vite-plugin-uni-manifest'
import UniPages from '@uni-helper/vite-plugin-uni-pages'
import UnoCSS from 'unocss/vite'
import { defineConfig } from 'vite'

// 该插件是 CommonJS 包，在 ESM 下默认导出会多包一层
const uni = (uniPlugin as unknown as { default?: typeof uniPlugin }).default ?? uniPlugin

export default defineConfig({
  envDir: 'env',
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } },
  plugins: [
    UniPages({ subPackages: ['src/pages-account', 'src/pages-device', 'src/pages-space'], dts: 'src/uni-pages.d.ts' }),
    UniManifest(),
    uni(),
    UnoCSS(),
  ],
  build: { target: 'es6' },
})
