<div align="center">

<a href="https://mqttsnet.com"><img src="./docs/images/logo.png" alt="thinglinks" width="200"></a>

# thinglinks 移动端

**thinglinks 物联网平台的开源移动端 — iOS · 安卓 · 小程序**

[English](README.md) | 简体中文 | [日本語](README.ja.md) | [한국어](README.ko.md)

[![iOS](https://img.shields.io/badge/iOS-17+-black?style=flat-square&logo=apple)](https://developer.apple.com/swiftui/)
[![Android](https://img.shields.io/badge/Android-8.0+-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/compose)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![Vue](https://img.shields.io/badge/Vue-3.4-brightgreen?style=flat-square&logo=vuedotjs)](https://vuejs.org/)
[![uni-app](https://img.shields.io/badge/uni--app-5.x-2B9939?style=flat-square)](https://uniapp.dcloud.net.cn/)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue?style=flat-square)](LICENSE)
[![GitHub Stars](https://img.shields.io/github/stars/mqttsnet/thinglinks-mobile?style=flat-square)](https://github.com/mqttsnet/thinglinks-mobile/stargazers)
[![GitHub Forks](https://img.shields.io/github/forks/mqttsnet/thinglinks-mobile?style=flat-square)](https://github.com/mqttsnet/thinglinks-mobile/network/members)

<br>

[![Website](https://img.shields.io/badge/Website-mqttsnet.com-blue?style=for-the-badge)](https://mqttsnet.com)
[![Platform](https://img.shields.io/badge/GitHub-mqttsnet/thinglinks-181717?style=for-the-badge&logo=github)](https://github.com/mqttsnet/thinglinks)
[![Docs](https://img.shields.io/badge/Docs-Documentation-green?style=for-the-badge)](https://mqttsnet.yuque.com/trgbro/thinglinks)

</div>

---

> **开发中。** 移动端正在全新重写。登录、选择和切换企业、菜单和语言切换已经连接服务端走通：iOS 和安卓在模拟器上，小程序在模拟运行环境里。真机、小程序开发者工具、应用商店和正式环境还没有验证，不能用于生产。

## 项目简介

thinglinks 移动端是 [thinglinks](https://github.com/mqttsnet/thinglinks) 多租户物联网平台的手机客户端。iOS 和安卓各用原生界面，共享网络、登录态和物模型逻辑；微信、支付宝、抖音小程序由同一套代码构建。颜色、图标和测试用例各端共用一份源头。

## 当前进度

| 内容 | 状态 |
|------|------|
| 工程骨架、设计变量、图标 | 已完成 |
| 网络请求、错误处理、令牌刷新 | 已完成，有单元测试 |
| 手机号登录、企业、空间、房间和成员 | 三端已完成。登录、选择和切换企业已连接服务端走通，设备页面没有连过真实数据 |
| 平台配置的菜单、中英文切换 | 三端已完成，已连接服务端走通 |
| 微信登录 | 只有小程序支持，还没有用真实微信账号验证 |
| 添加设备、设备面板、历史、告警 | 还没有做界面 |
| iOS App | 在模拟器里运行过，没有在真机上试过 |
| 安卓 App | 在安卓 8 和安卓 16 模拟器里运行过，没有在真机上试过 |
| 小程序 | 三家都能构建，在模拟运行环境里走通过；没有用开发者工具和真机试过，也没有上线 |

先做 iOS、安卓和微信小程序，支付宝和抖音小程序之后上线。功能范围见[功能与权限](docs/app-features-and-permissions.md)。

## 系统架构

```mermaid
flowchart LR
    D["design<br/>设计变量和图标"] --> I & A & M
    S["shared<br/>Kotlin Multiplatform"] --> I["iOS<br/>SwiftUI"] & A["Android<br/>Jetpack Compose"]
    I & A & M["小程序<br/>uni-app + Vue 3"] --> G["thinglinks 网关"]
```

`design/` 为各端生成原生资源。`contracts/` 存放测试用例，Kotlin 共享逻辑和小程序都要跑同一份，保证行为一致。

## 技术栈

| 平台 | 技术 | 最低版本 |
|------|------|------|
| iOS | Swift 6, SwiftUI | iOS 17 |
| Android | Kotlin, Jetpack Compose, Material 3 | Android 8.0 (API 26) |
| 共享逻辑 | Kotlin Multiplatform, Ktor, kotlinx.serialization, SKIE | — |
| 小程序 | uni-app, Vue 3, TypeScript, Pinia, TanStack Query, UnoCSS | 以各平台要求为准 |

## 快速开始

### 环境要求

| 开发内容 | 需要 |
|------|------|
| iOS | macOS, Xcode (已验证 27.3), JDK 17+ |
| Android | Android Studio, Android SDK 37, JDK 17+ |
| 小程序 | Node.js 22.22.2+, pnpm 12, 对应平台的开发者工具 |
| 图标和设计变量 | Node.js 22.22.2+, pnpm 12 |

请先启动 [thinglinks 服务端](https://github.com/mqttsnet/thinglinks)。客户端默认连接本机网关 `http://127.0.0.1:18760/api`，安卓模拟器通过 `http://10.0.2.2:18760/api` 访问同一地址。没有服务端也能打开，看到的是未登录界面。

```bash
git clone https://github.com/mqttsnet/thinglinks-mobile.git
```

### iOS

用 Xcode 打开工程，运行 `ThingLinks` scheme。第一次构建会下载 Kotlin 工具链，耗时较长。

```bash
open app/iosApp/ThingLinks.xcodeproj
```

### Android

用 Android Studio 打开 `app/` 运行 `androidApp`，也可以用命令行构建。没有找到安卓 SDK 时会自动跳过安卓模块。

```bash
cd app && ./gradlew :androidApp:assembleDevDebug
```

### 小程序

```bash
cd miniprogram && pnpm install
```

```bash
pnpm dev:weixin
```

再用微信开发者工具打开 `miniprogram/dist/dev/mp-weixin`。支付宝和抖音分别用 `pnpm dev:alipay`、`pnpm dev:douyin`。`pnpm dev:h5` 只用于在浏览器里预览。

### 配置

自己的配置写到下面的文件，这些文件不会提交到 Git。

| 开发内容 | 文件 | 配置项 |
|------|------|------|
| iOS | `app/iosApp/Config/Dev.local.xcconfig` | `TL_BASE_URL`, `TL_CLIENT_ID`, `TL_CLIENT_SECRET`, `DEVELOPMENT_TEAM` |
| Android | `app/local.properties` | `thinglinks.dev.baseUrl`, `thinglinks.dev.clientId`, `thinglinks.dev.clientSecret` |
| 小程序 | `miniprogram/env/.env.dev.local` | `VITE_BASE_URL`, `VITE_CLIENT_ID`, `VITE_CLIENT_SECRET`, `TL_WEIXIN_APPID`, `TL_DOUYIN_APPID` |

客户端标识和密钥要与服务端 `def_client` 表里的记录一致。它们会打进安装包，不能当作机密。除本机开发地址外，服务地址必须使用 HTTPS。`.xcconfig` 文件里的 `//` 要写成 `/$()/`。

上面是开发环境的配置，不写也能构建。测试和生产环境见[多环境](docs/foundation/environments.md)。

### 图标和设计变量

修改 `design/` 下的源文件后重新生成，并把生成物一起提交。

```bash
cd design && pnpm install && pnpm build
```

### 测试

```bash
cd app && ./gradlew :shared:jvmTest
```

```bash
cd miniprogram && pnpm test && pnpm type-check
```

```bash
cd design && pnpm test && pnpm check
```

## 项目结构

```text
thinglinks-mobile/
├── app/                 原生 App（Gradle 根目录）
│   ├── shared/          Kotlin Multiplatform 共享逻辑
│   ├── iosApp/          iOS 工程
│   ├── androidApp/      安卓入口
│   └── android/         安卓 core 和 feature 模块
├── miniprogram/         微信、支付宝、抖音小程序
├── design/              设计变量和图标的源头
├── contracts/           各端共用的测试用例
├── docs/                工程规范、组件登记
├── licenses/            第三方组件及协议
└── scripts/             仓库检查脚本
```

## 文档

- [工程规范](docs/CONVENTIONS.md) — 目录、组件、图标、设计变量、协议
- [组件登记](docs/components.md) — 组件清单和各端进度
- [功能与权限](docs/app-features-and-permissions.md) — 正在做的功能，以及权限怎么判断
- [登录接口清单](docs/app-login-api.md)
- [底层能力](docs/foundation/README.md) — 多环境、隐私同意、日志、请求、缓存、扫码和链接等
- [设计变量、图标和插图](design/README.md)
- [平台官方文档](https://mqttsnet.yuque.com/trgbro/thinglinks) — 服务端部署和使用
- [更新日志](CHANGELOG.md)

## 使用与授权

thinglinks 移动端采用 [Apache License 2.0](LICENSE)，与 thinglinks 1.5.0 开源版一致。移动端完全开源，没有商业版，也不需要许可密钥。你可以使用、修改和分发，包括用于商业用途。

按 Apache License 2.0 分发时：

- 附上 LICENSE 与 NOTICE；
- 保留源代码中的版权、作者及归属声明；
- 在修改过的文件中注明修改。

Apache License 2.0 不授予商标使用权。发布自己的版本之前，请更换应用名称、图标和应用标识，详见[品牌使用](TRADEMARKS.md)。

[Apache License 2.0](LICENSE) · [组件许可说明](licenses/README.md) · [品牌使用](TRADEMARKS.md)

## Star 趋势

<a href="https://star-history.com/#mqttsnet/thinglinks-mobile&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date" />
  </picture>
</a>

## 贡献者

感谢所有为本项目做出贡献的优秀开发者！

<a href="https://github.com/mqttsnet/thinglinks-mobile/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=mqttsnet/thinglinks-mobile&max=100&columns=12" alt="Contributors" />
</a>

欢迎参与贡献！请查阅[贡献者指南](CONTRIBUTING.md)和[行为准则](CODE_OF_CONDUCT.md)。

## 联系我们

- 问题反馈：[GitHub Issues](https://github.com/mqttsnet/thinglinks-mobile/issues)
- 提交 PR：[GitHub Pull Requests](https://github.com/mqttsnet/thinglinks-mobile/pulls)
- 安全漏洞：[安全策略](.github/SECURITY.md)
- 商业合作：[mqttsnet@163.com](mailto:mqttsnet@163.com)
- 更多帮助：[技术支持](SUPPORT.md)

> **声明：** 移动端的 Bug 反馈、功能建议、技术讨论的**唯一官方渠道**为 [GitHub Issues](https://github.com/mqttsnet/thinglinks-mobile/issues)。服务端和管理后台的问题请提交到[主仓](https://github.com/mqttsnet/thinglinks/issues)。

<table>
  <tr>
    <td align="center">
      <img src="docs/images/wechat-mp.png" width="200" alt="微信搜一搜 MqttsNet"><br>
      <sub>微信搜一搜 MqttsNet</sub>
    </td>
  </tr>
</table>

## 致谢

- [thinglinks](https://github.com/mqttsnet/thinglinks) — 移动端对接的物联网平台
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html), [Ktor](https://ktor.io/), [SKIE](https://skie.touchlab.co/) — iOS 和安卓的共享逻辑
- [uni-app](https://github.com/dcloudio/uni-app), [TanStack Query](https://tanstack.com/query) — 小程序基础
- [Now in Android](https://github.com/android/nowinandroid), [Home Assistant](https://github.com/home-assistant/iOS), [Confetti](https://github.com/joreilly/Confetti) — 工程结构参考

## 法律声明

[Apache License 2.0](LICENSE) · [NOTICE](NOTICE) · [组件许可说明](licenses/README.md) · [更新日志](CHANGELOG.md)

---

<div align="center">

Copyright &copy; 2019-present [MqttsNet](https://mqttsnet.com). All rights reserved.

</div>
