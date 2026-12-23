// uni-app 启动时就要读取这两个文件，而它们由插件生成，所以首次安装先放占位内容
import { existsSync, writeFileSync } from 'node:fs'

const placeholders = {
  'src/manifest.json': { name: 'ThingLinks', appid: '', vueVersion: '3' },
  'src/pages.json': { pages: [{ path: 'pages/home/index' }] },
}
for (const [file, content] of Object.entries(placeholders)) {
  const url = new URL(`../${file}`, import.meta.url)
  if (!existsSync(url)) writeFileSync(url, `${JSON.stringify(content, null, 2)}\n`)
}
