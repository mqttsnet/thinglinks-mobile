<div align="center">

<a href="https://mqttsnet.com"><img src="./docs/images/logo.png" alt="thinglinks" width="200"></a>

# thinglinks Mobile

**Open-source mobile client for the thinglinks IoT platform — iOS · Android · Mini programs**

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md) | [한국어](README.ko.md)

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

> **Under development.** This is a complete rewrite. Sign-in, choosing and switching tenants, menus and language switching have been verified against a server: the iOS and Android apps in simulators, the mini programs in a simulated runtime. Real devices, the mini program developer tools, the app stores and production environments have not been verified yet, so it is not ready for production.

## About

thinglinks Mobile is the mobile client for the [thinglinks](https://github.com/mqttsnet/thinglinks) multi-tenant IoT platform. The iOS and Android apps have native interfaces and share networking, session and thing-model logic. The mini programs for WeChat, Alipay and Douyin come from a single codebase. Colors, icons and test cases have one source for every platform.

## Status

| Area | Current state |
|------|------|
| Project skeleton, design tokens, icons | Done |
| Networking, error handling, token refresh | Done, with unit tests |
| Sign-in with a phone number, tenants, spaces, rooms and members | Done on all platforms. Sign-in and choosing and switching tenants have been verified against a server; the device pages have not been used with real data |
| Menus configured on the platform, switching between Chinese and English | Done on all platforms and verified against a server |
| Sign-in with WeChat | Mini program only, not yet verified with a real WeChat account |
| Adding devices, device panels, history, alarms | No interface yet |
| iOS app | Runs in the simulator; not yet tried on a device |
| Android app | Runs on Android 8 and Android 16 emulators; not yet tried on a device |
| Mini programs | All three build and have been verified in a simulated runtime; not yet tried in the developer tools or on a device, and not published |

iOS, Android and the WeChat mini program come first; the Alipay and Douyin mini programs will be published later. For the scope, see [features and permissions](docs/app-features-and-permissions.md) (Chinese).

## Architecture

```mermaid
flowchart LR
    D["design<br/>tokens and icons"] --> I & A & M
    S["shared<br/>Kotlin Multiplatform"] --> I["iOS<br/>SwiftUI"] & A["Android<br/>Jetpack Compose"]
    I & A & M["Mini programs<br/>uni-app + Vue 3"] --> G["thinglinks gateway"]
```

`design/` generates native resources for each platform. `contracts/` holds test cases that the shared Kotlin code and the mini programs both run, so that they behave the same.

## Tech Stack

| Platform | Technology | Minimum version |
|------|------|------|
| iOS | Swift 6, SwiftUI | iOS 17 |
| Android | Kotlin, Jetpack Compose, Material 3 | Android 8.0 (API 26) |
| Shared logic | Kotlin Multiplatform, Ktor, kotlinx.serialization, SKIE | — |
| Mini programs | uni-app, Vue 3, TypeScript, Pinia, TanStack Query, UnoCSS | Set by each platform |

## Quick Start

### Requirements

| To develop | You need |
|------|------|
| iOS | macOS, Xcode (tested with 27.3), JDK 17+ |
| Android | Android Studio, Android SDK 37, JDK 17+ |
| Mini programs | Node.js 22.22.2+, pnpm 12, the developer tool of the target platform |
| Icons and tokens | Node.js 22.22.2+, pnpm 12 |

Start the [thinglinks server](https://github.com/mqttsnet/thinglinks) first. The clients connect to the local gateway at `http://127.0.0.1:18760/api` by default; the Android emulator reaches the same address through `http://10.0.2.2:18760/api`. Without a server you can still open the clients and see the signed-out screens.

```bash
git clone https://github.com/mqttsnet/thinglinks-mobile.git
```

### iOS

Open the project in Xcode and run the `ThingLinks` scheme. The first build downloads the Kotlin toolchain and takes longer.

```bash
open app/iosApp/ThingLinks.xcodeproj
```

### Android

Open `app/` in Android Studio and run `androidApp`, or build from the command line. The Android modules are skipped when no Android SDK is found.

```bash
cd app && ./gradlew :androidApp:assembleDevDebug
```

### Mini programs

```bash
cd miniprogram && pnpm install
```

```bash
pnpm dev:weixin
```

Then open `miniprogram/dist/dev/mp-weixin` in WeChat DevTools. Use `pnpm dev:alipay` or `pnpm dev:douyin` for the other platforms. `pnpm dev:h5` is only for previewing in a browser.

### Configuration

Put your own settings in these files. They are ignored by Git.

| To develop | File | Settings |
|------|------|------|
| iOS | `app/iosApp/Config/Dev.local.xcconfig` | `TL_BASE_URL`, `TL_CLIENT_ID`, `TL_CLIENT_SECRET`, `DEVELOPMENT_TEAM` |
| Android | `app/local.properties` | `thinglinks.dev.baseUrl`, `thinglinks.dev.clientId`, `thinglinks.dev.clientSecret` |
| Mini programs | `miniprogram/env/.env.dev.local` | `VITE_BASE_URL`, `VITE_CLIENT_ID`, `VITE_CLIENT_SECRET`, `TL_WEIXIN_APPID`, `TL_DOUYIN_APPID` |

The client ID and secret must match a record in the `def_client` table of your server. They are packed into the app, so do not treat them as secrets. Addresses other than local development ones must use HTTPS. In `.xcconfig` files, write `//` as `/$()/`.

These files are for the development environment, which builds without any of them. For the test and production environments, see [environments](docs/foundation/environments.md) (Chinese).

### Icons and design tokens

Edit the sources in `design/`, regenerate, and commit the generated files together.

```bash
cd design && pnpm install && pnpm build
```

### Tests

```bash
cd app && ./gradlew :shared:jvmTest
```

```bash
cd miniprogram && pnpm test && pnpm type-check
```

```bash
cd design && pnpm test && pnpm check
```

## Project Structure

```text
thinglinks-mobile/
├── app/                 Native apps (Gradle root)
│   ├── shared/          Kotlin Multiplatform shared logic
│   ├── iosApp/          iOS app
│   ├── androidApp/      Android entry point
│   └── android/         Android core and feature modules
├── miniprogram/         WeChat, Alipay and Douyin mini programs
├── design/              Source of design tokens and icons
├── contracts/           Test cases shared by all platforms
├── docs/                Conventions and component registry
├── licenses/            Third-party components and licenses
└── scripts/             Repository checks
```

## Documentation

- [Engineering conventions](docs/CONVENTIONS.md) (Chinese) — layout, components, icons, tokens, licensing
- [Component registry](docs/components.md) (Chinese) — components and their progress on each platform
- [Features and permissions](docs/app-features-and-permissions.md) (Chinese) — what is being built and how permissions are checked
- [Sign-in API](docs/app-login-api.md) (Chinese)
- [Foundation](docs/foundation/README.md) (Chinese) — environments, privacy consent, logging, networking, caching, links and more
- [Design tokens, icons and illustrations](design/README.md) (Chinese)
- [Platform documentation](https://mqttsnet.yuque.com/trgbro/thinglinks) (Chinese) — server deployment and usage
- [Changelog](CHANGELOG.md) (Chinese)

## Use and licensing

thinglinks Mobile is licensed under the [Apache License 2.0](LICENSE), the same license as thinglinks 1.5.0. It is fully open source: there is no commercial edition of this client and no license key. You may use, modify and distribute it, including commercially.

When you distribute it under the Apache License 2.0:

- include LICENSE and NOTICE;
- retain the copyright, author and attribution notices in the source code;
- mark the files you have changed.

The Apache License 2.0 grants no trademark rights. Replace the app name, icon and identifier before you publish your own build; see [Brand usage](TRADEMARKS.md).

[Apache License 2.0](LICENSE) · [Component licenses](licenses/README.md) · [Brand usage](TRADEMARKS.md)

## Star History

<a href="https://star-history.com/#mqttsnet/thinglinks-mobile&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date" />
  </picture>
</a>

## Contributors

Thanks to all the wonderful people who contribute to this project!

<a href="https://github.com/mqttsnet/thinglinks-mobile/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=mqttsnet/thinglinks-mobile&max=100&columns=12" alt="Contributors" />
</a>

Want to contribute? Check out the [Contributor Guide](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md).

## Contact

- Issues: [GitHub Issues](https://github.com/mqttsnet/thinglinks-mobile/issues)
- Pull Requests: [GitHub PRs](https://github.com/mqttsnet/thinglinks-mobile/pulls)
- Security: [Security policy](.github/SECURITY.md)
- Business Cooperation: [mqttsnet@163.com](mailto:mqttsnet@163.com)
- More ways to get help: [Support](SUPPORT.md)

> **Note:** The **only official channel** for bug reports, feature requests and discussions about the mobile client is [GitHub Issues](https://github.com/mqttsnet/thinglinks-mobile/issues). Report server and web console problems in the [main repository](https://github.com/mqttsnet/thinglinks/issues).

<table>
  <tr>
    <td align="center">
      <img src="docs/images/wechat-mp.png" width="200" alt="WeChat: MqttsNet"><br>
      <sub>WeChat: MqttsNet</sub>
    </td>
  </tr>
</table>

## Acknowledgments

- [thinglinks](https://github.com/mqttsnet/thinglinks) — the IoT platform behind this client
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html), [Ktor](https://ktor.io/), [SKIE](https://skie.touchlab.co/) — shared logic for iOS and Android
- [uni-app](https://github.com/dcloudio/uni-app), [TanStack Query](https://tanstack.com/query) — mini program foundation
- [Now in Android](https://github.com/android/nowinandroid), [Home Assistant](https://github.com/home-assistant/iOS), [Confetti](https://github.com/joreilly/Confetti) — project structure references

## Legal notices

[Apache License 2.0](LICENSE) · [NOTICE](NOTICE) · [Component licenses](licenses/README.md) · [Changelog](CHANGELOG.md)

---

<div align="center">

Copyright &copy; 2019-present [MqttsNet](https://mqttsnet.com). All rights reserved.

</div>
