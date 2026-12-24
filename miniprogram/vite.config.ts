import uniPlugin from '@dcloudio/vite-plugin-uni'
import UniManifest from '@uni-helper/vite-plugin-uni-manifest'
import UniPages from '@uni-helper/vite-plugin-uni-pages'
import { fileURLToPath } from 'node:url'
import UnoCSS from 'unocss/vite'
import { defineConfig } from 'vite'
import { abortController } from './scripts/abort-controller'
import { ariaRole } from './scripts/aria-role'
import { loadBuildEnv } from './scripts/build-env'

// 该插件是 CommonJS 包，在 ESM 下默认导出会多包一层
const uni = (uniPlugin as unknown as { default?: typeof uniPlugin }).default ?? uniPlugin

// Vite 自己只认识 development 和 production，这里按 TL_ENV 读好再交给它，进程里的值优先级最高
Object.assign(process.env, loadBuildEnv())

// 预览页只在 H5 开发时存在，不进任何产物
const previews = process.env.UNI_PLATFORM === 'h5' && process.env.NODE_ENV === 'development' ? ['src/pages-preview'] : []

export default defineConfig({
  envDir: 'env',
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } },
  plugins: [
    abortController(),
    // 分包自己的组件放在分包目录的 components 里，不占主包，也不是页面
    UniPages({ subPackages: ['src/pages-account', 'src/pages-space', ...previews], exclude: ['**/components/**'], dts: 'src/uni-pages.d.ts' }),
    UniManifest(),
    uni({ vueOptions: { template: { compilerOptions: { nodeTransforms: [ariaRole] } } } }),
    UnoCSS(),
  ],
  build: { target: 'es6' },
})
