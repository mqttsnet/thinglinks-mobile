/**
 * 把小程序上传到平台后台，生成体验版。提交审核和发布仍然在平台后台操作。
 *
 *   TL_ENV=prod pnpm run upload weixin          检查配置，只显示要执行的命令
 *   TL_ENV=prod pnpm run upload weixin --run    构建并上传
 *
 * 用各平台官方的命令行工具，运行时临时下载，不加进依赖。版本号取自 package.json。
 */
import { spawnSync } from 'node:child_process'
import { existsSync, readFileSync } from 'node:fs'
import { fileURLToPath, pathToFileURL } from 'node:url'
import { loadEnv } from 'vite'

const ROOT = fileURLToPath(new URL('..', import.meta.url))

/**
 * key：上传密钥默认放在哪里，也可以用环境变量写别的路径。
 * commands：依次执行的命令。升级工具时先看它的说明，参数可能会变
 */
const PLATFORMS = {
  weixin: {
    appId: 'TL_WEIXIN_APPID',
    key: { file: 'keys/weixin.key', variable: 'TL_WEIXIN_UPLOAD_KEY' },
    // 不同的机器人各有一个体验版，测试和正式互不覆盖
    commands: ({ appId, keyPath, version, env }) => [
      ['miniprogram-ci@2.1.31', 'upload', '--pp', 'dist/build/mp-weixin', '--pkp', keyPath, '--appid', appId, '--uv', version, '-r', env === 'prod' ? '1' : '2', '--use-project-config', 'true'],
    ],
  },
  alipay: {
    appId: 'TL_ALIPAY_APPID',
    key: { file: 'keys/alipay.json', variable: 'TL_ALIPAY_UPLOAD_KEY' },
    commands: ({ appId, keyPath, version }) => [
      ['minidev@2.2.5', 'upload', '--app-id', appId, '--project', 'dist/build/mp-alipay', '--version', version, '--identity-key-path', keyPath],
    ],
  },
  douyin: {
    appId: 'TL_DOUYIN_APPID',
    key: { file: 'keys/douyin.token', variable: 'TL_DOUYIN_UPLOAD_KEY' },
    // 它只能从参数接收令牌，不能给文件路径
    commands: ({ appId, readKey, version, env }) => [
      ['tt-ide-cli@0.1.35', 'set-app-config', appId, '--token', readKey()],
      ['tt-ide-cli@0.1.35', 'upload', '-v', version, '-c', `${version} ${env}`, 'dist/build/mp-toutiao'],
    ],
  },
}

/** 检查配置，返回要执行的命令。缺什么一次说清楚 */
export function planUpload(name, { env, values, version, exists, read }) {
  const platform = PLATFORMS[name]
  if (!platform) throw new Error(`平台写 ${Object.keys(PLATFORMS).join('、')} 中的一个`)
  const appId = values[platform.appId]
  const keyPath = values[platform.key.variable] || platform.key.file
  const problems = [
    !['test', 'prod'].includes(env) && '用 TL_ENV 指定 test 或 prod，开发环境的包连的是本机，不能上传',
    !appId && `缺少 AppID，请在 env/.env.local 里填写 ${platform.appId}`,
    !exists(keyPath) && `没有找到上传密钥 ${keyPath}，也可以用环境变量 ${platform.key.variable} 写它的路径`,
  ].filter(Boolean)
  if (problems.length) throw new Error(`不能上传：\n${problems.map(item => `- ${item}`).join('\n')}`)
  return platform.commands({ appId, keyPath, version, env, readKey: () => read(keyPath).trim() })
}

/** 显示命令时遮住令牌 */
export const describeCommand = args => args.map((arg, index) => args[index - 1] === '--token' ? '***' : arg).join(' ')

function run(args, env) {
  const { status } = spawnSync('pnpm', args, { cwd: ROOT, stdio: 'inherit', env: { ...process.env, TL_ENV: env } })
  if (status !== 0) process.exit(status ?? 1)
}

function main([name, ...options]) {
  const env = process.env.TL_ENV
  const { version } = JSON.parse(readFileSync(`${ROOT}package.json`, 'utf8'))
  const commands = planUpload(name, {
    env,
    version,
    values: loadEnv(env || 'dev', `${ROOT}env`, 'TL_'),
    exists: path => existsSync(new URL(path, pathToFileURL(ROOT))),
    read: path => readFileSync(new URL(path, pathToFileURL(ROOT)), 'utf8'),
  })
  console.log(`${name} ${env} ${version}`)
  for (const command of commands) console.log(`  pnpm dlx ${describeCommand(command)}`)
  if (!options.includes('--run')) return console.log('只检查了配置，加上 --run 才会构建并上传')
  run([`build:${name}`], env)
  for (const command of commands) run(['dlx', ...command], env)
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  try {
    main(process.argv.slice(2))
  }
  catch (error) {
    console.error(error.message)
    process.exit(1)
  }
}
