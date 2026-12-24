# Component licenses

The root [Apache License 2.0](../LICENSE) covers project-owned code, icons and documentation. The project name and logo are not covered, see [brand usage](../TRADEMARKS.md). The components below keep their own licenses. All of them can be used in an Apache-2.0 project. There are no GPL, LGPL or AGPL components among the runtime dependencies.

自有代码、图标和文档采用 [Apache License 2.0](../LICENSE)，项目名称和标志不在授权范围内，见[品牌使用](../TRADEMARKS.md)。下列组件沿用各自的许可证，都可以用于 Apache-2.0 项目；运行时依赖中没有 GPL、LGPL、AGPL 组件。

Versions follow [libs.versions.toml](../app/gradle/libs.versions.toml), [miniprogram/pnpm-lock.yaml](../miniprogram/pnpm-lock.yaml) and [design/pnpm-lock.yaml](../design/pnpm-lock.yaml). Licenses were read from the published package metadata on 2026-12-23. 版本以上述文件为准，许可证取自各软件包发布时填写的信息，核对日期 2026-12-23。

## Third-party files in this repository / 仓库内的第三方文件

| Files / 文件 | Source / 来源 | License / 许可证 |
| --- | --- | --- |
| `app/gradlew`, `app/gradlew.bat`, `app/gradle/wrapper/gradle-wrapper.jar` | [Gradle Wrapper](https://github.com/gradle/gradle) 9.8.1 | Apache-2.0 |

The icons in `design/icons` were drawn for this project. No fonts are bundled. `design/icons` 里的图标为本项目绘制，仓库不包含字体文件。

## Included in the iOS and Android apps / 打进 iOS 和安卓 App

| Component / 组件 | Version / 版本 | Platform / 平台 | License / 许可证 |
| --- | --- | --- | --- |
| [Kotlin standard library](https://github.com/JetBrains/kotlin) | 2.5.0 | iOS, Android | Apache-2.0 |
| [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) | 1.11.0 | iOS, Android | Apache-2.0 |
| [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization) | 1.13.0 | iOS, Android | Apache-2.0 |
| [kotlinx-io](https://github.com/Kotlin/kotlinx-io) | 0.9.3 | iOS, Android | Apache-2.0 |
| [Ktor Client](https://github.com/ktorio/ktor) | 3.6.3 | iOS, Android | Apache-2.0 |
| [SKIE](https://github.com/touchlab/SKIE) runtime | 0.10.17 | iOS | Apache-2.0 |
| [OkHttp](https://github.com/square/okhttp) | 5.5.1 | Android | Apache-2.0 |
| [Okio](https://github.com/square/okio) | 3.18.2 | Android | Apache-2.0 |
| [SLF4J API](https://github.com/qos-ch/slf4j) | 2.0.20 | Android | MIT |
| [Jetpack Compose](https://developer.android.com/jetpack/androidx/releases/compose) | BOM 2026.12.00 | Android | Apache-2.0 |
| [AndroidX Activity](https://developer.android.com/jetpack/androidx/releases/activity) | 1.13.1 | Android | Apache-2.0 |
| [AndroidX Lifecycle](https://developer.android.com/jetpack/androidx/releases/lifecycle) | 2.11.1 | Android | Apache-2.0 |
| [AndroidX Navigation](https://developer.android.com/jetpack/androidx/releases/navigation) | 2.10.2 | Android | Apache-2.0 |
| [AndroidX CameraX](https://developer.android.com/jetpack/androidx/releases/camera) | 1.7.0 | Android | Apache-2.0 |
| [LibYuv](https://chromium.googlesource.com/libyuv/libyuv/), bundled in CameraX | with CameraX | Android | BSD-3-Clause |
| [ZXing core](https://github.com/zxing/zxing) | 3.6.0 | Android | Apache-2.0 |

## Included in the mini programs / 打进小程序

| Component / 组件 | Version / 版本 | License / 许可证 |
| --- | --- | --- |
| [uni-app](https://github.com/dcloudio/uni-app) runtime | 5.39 (3.0.0-5030920261208003) | Apache-2.0 |
| [Vue](https://github.com/vuejs/core) | 3.4.21 | MIT |
| [Pinia](https://github.com/vuejs/pinia) | 2.1.7 | MIT |
| [TanStack Query](https://github.com/TanStack/query) for Vue | 5.108.9 | MIT |
| [uqr](https://github.com/unjs/uqr) | 0.1.3 | MIT |

## Copyright notices / 版权声明

Required by the MIT and BSD licenses. MIT 和 BSD 许可证要求附上。

- SLF4J API — Copyright (c) 2004-2023 QOS.ch
- LibYuv, bundled in CameraX — Copyright 2011 The LibYuv Project Authors. All rights reserved.
- Vue — Copyright (c) 2018-present, Yuxi (Evan) You
- Pinia — Copyright (c) 2019-present Eduardo San Martin Morote
- TanStack Query for Vue — Copyright (c) 2021-present Tanner Linsley
- uqr — Copyright (c) Project Nayuki; Copyright (c) 2023 Anthony Fu

The license texts are in [texts](texts). The “Open source licenses” page of each app is generated from this file by `node scripts/generate-licenses.mjs`. 许可证全文在 [texts](texts)，各端“开源许可”页面由该脚本从本文件生成。

## Build and test tools / 构建和测试工具

These are not part of the released apps. 以下工具不会进入发布的产物。

| Component / 组件 | Version / 版本 | License / 许可证 |
| --- | --- | --- |
| [Gradle](https://github.com/gradle/gradle) | 9.8.1 | Apache-2.0 |
| [Android Gradle Plugin](https://developer.android.com/build/releases/gradle-plugin) | 9.4.1 | Apache-2.0 |
| [Compose UI Test](https://developer.android.com/jetpack/androidx/releases/compose-ui), [AndroidX Test](https://developer.android.com/jetpack/androidx/releases/test) | BOM 2026.12.00 / runner 1.7.0, orchestrator 1.6.1 | Apache-2.0, tests only / 仅测试 |
| [MockWebServer](https://github.com/square/okhttp/tree/master/mockwebserver) | 5.5.1 | Apache-2.0, tests only / 仅测试 |
| [JUnit 4](https://github.com/junit-team/junit4), via kotlin-test / 由 kotlin-test 带入 | 4.13.2 | EPL-1.0, tests only / 仅测试，不打进 App |
| [Kotlin Gradle plugins](https://github.com/JetBrains/kotlin) | 2.5.0 | Apache-2.0 |
| [ktlint](https://github.com/pinterest/ktlint) | 1.8.0 | MIT |
| [Vite](https://github.com/vitejs/vite) / [Vitest](https://github.com/vitest-dev/vitest) | 5.2.8 / 3.2.7 | MIT |
| [TypeScript](https://github.com/microsoft/TypeScript) | 6.0.3 | Apache-2.0 |
| [vue-tsc](https://github.com/vuejs/language-tools) | 3.4.4 | MIT |
| [UnoCSS](https://github.com/unocss/unocss) / [unocss-applet](https://github.com/unocss-applet/unocss-applet) | 66.14.0 / 0.18.3 | MIT |
| [ESLint](https://github.com/eslint/eslint) / [typescript-eslint](https://github.com/typescript-eslint/typescript-eslint) | 10.17.0 / 8.77.0 | MIT |
| [eslint-plugin-vue](https://github.com/vuejs/eslint-plugin-vue) / [vue-eslint-parser](https://github.com/vuejs/vue-eslint-parser) | 10.14.0 / 10.5.1 | MIT |
| [ESLint Stylistic](https://github.com/eslint-stylistic/eslint-stylistic) / [eslint-plugin-perfectionist](https://github.com/azat-io/eslint-plugin-perfectionist) | 6.1.0 / 5.14.0 | MIT |
| [uni-helper](https://github.com/uni-helper) plugins and types | see lockfile / 见锁定文件 | MIT |
| [miniprogram-api-typings](https://github.com/wechat-miniprogram/api-typings) | 5.3.2 | MIT |
| [SVGO](https://github.com/svg/svgo) | 4.1.0 | MIT |
| [svg2vectordrawable](https://github.com/Ashung/svg2vectordrawable) | 2.9.1 | MIT |

## Check the full npm dependency tree / 检查全部 npm 依赖

```bash
cd miniprogram && node ../scripts/check-licenses.mjs
```

```bash
cd design && node ../scripts/check-licenses.mjs
```

The rules for adding dependencies and assets are in section 12 of the [conventions](../docs/CONVENTIONS.md#12-协议) (Chinese). 新增依赖和素材的规则见[工程规范第 12 节](../docs/CONVENTIONS.md#12-协议)。

[Apache License 2.0](../LICENSE) · [NOTICE](../NOTICE) · [Brand usage](../TRADEMARKS.md)
