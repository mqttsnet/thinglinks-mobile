# 多环境

打包时选定，运行中不能切换，避免线上包被切到测试环境。

| | 开发 `dev` | 测试 `test` | 生产 `prod` |
|---|---|---|---|
| iOS | scheme `ThingLinks` | `ThingLinks-Test` | `ThingLinks-Prod` |
| 安卓 | `assembleDevDebug` | `assembleQaDebug` | `assembleProdRelease` |
| 小程序 | `pnpm build:weixin` | `TL_ENV=test pnpm build:weixin` | `TL_ENV=prod pnpm build:weixin` |
| 应用编号后缀 | `.dev` | `.test` | 无 |
| HTTP | 允许 | 允许 | 只能用 HTTPS |
| 界面上的标识 | 显示 | 显示 | 不显示 |
| 调试日志 | 输出 | 输出 | 不输出 |

安卓插件不允许变体名以 `test` 开头，所以测试环境的变体叫 `qa`，其他地方都叫 `test`。不带环境的 `assembleDebug` 会同时打三个环境。

## 配置写在哪里

都写在不提交到 Git 的文件里。

| | 文件 | 键名 |
|---|---|---|
| iOS | `app/iosApp/Config/` 下的 `Dev`、`Test`、`Prod.local.xcconfig`；三个环境共用的（例如签名团队）写 `App.local.xcconfig` | `TL_BASE_URL`、`TL_CLIENT_ID`、`TL_CLIENT_SECRET`、`TL_TERMS_URL`、`TL_PRIVACY_URL` |
| 安卓 | `app/local.properties` | `thinglinks.<环境>.baseUrl`、`.clientId`、`.clientSecret`、`.termsUrl`、`.privacyUrl` |
| 小程序 | `miniprogram/env/.env.<环境>.local`；共用的写 `env/.env.local` | `VITE_BASE_URL`、`VITE_CLIENT_ID`、`VITE_CLIENT_SECRET`、`VITE_TERMS_URL`、`VITE_PRIVACY_URL` |

协议版本是提交到仓库的，协议内容变了，三处一起加一：iOS 的 `App.xcconfig`、安卓的 `gradle.properties`、小程序的 `env/.env`。

## 没有配置时

- 开发环境用默认地址，什么都不写也能构建，CI 用的就是它。
- 测试环境缺少服务地址时停止构建。生产环境还要有两个协议地址，三个地址都必须是 HTTPS。报错会写清缺哪个键、写在哪个文件。

## 增加一个配置项

1. iOS：加到 `App.xcconfig` 或各环境的文件，再加到 `Info.plist` 和 `AppConfig.swift`；必填的加到 `Config/check.sh`。
2. 安卓：在 `androidApp/build.gradle.kts` 的变体里加一行 `field(...)`；必填的加到 `problemsOf`。
3. 小程序：加到 `env/.env*`、`src/env.d.ts` 和 `src/config.ts`；必填的加到 `scripts/build-env.ts`。
