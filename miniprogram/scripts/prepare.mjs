// uni-app 启动时就要读取这两个文件，类型检查要用到 uni-pages.d.ts，而它们都由插件生成，所以首次安装先放占位内容
import { existsSync, writeFileSync } from 'node:fs'

const jsonOf = content => `${JSON.stringify(content, null, 2)}\n`
const placeholders = {
  'src/manifest.json': jsonOf({ name: 'ThingLinks', appid: '', vueVersion: '3' }),
  'src/pages.json': jsonOf({ pages: [{ path: 'pages/home/index' }] }),
  // 构建一次以后才知道有哪些页面，在那之前不检查页面名称
  'src/uni-pages.d.ts': 'interface SwitchTabOptions { url: string }\n\ndeclare module \'virtual:uni-pages\' {\n  export type LocationUrl = string\n}\n',
}
for (const [file, content] of Object.entries(placeholders)) {
  const url = new URL(`../${file}`, import.meta.url)
  if (!existsSync(url)) writeFileSync(url, content)
}
