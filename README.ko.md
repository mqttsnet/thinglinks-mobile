<div align="center">

<a href="https://mqttsnet.com"><img src="./docs/images/logo.png" alt="thinglinks" width="200"></a>

# thinglinks 모바일

**thinglinks IoT 플랫폼의 오픈 소스 모바일 클라이언트 — iOS · Android · 미니 프로그램**

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md) | 한국어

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

> **개발 중입니다.** 모바일 클라이언트를 완전히 새로 작성하고 있습니다. 로그인, 테넌트 선택과 전환, 메뉴, 언어 전환은 서버에 연결하여 동작을 확인했습니다. iOS와 Android는 시뮬레이터에서, 미니 프로그램은 모의 실행 환경에서 확인했습니다. 실제 기기, 미니 프로그램 개발자 도구, 앱 스토어, 운영 환경에서는 아직 검증하지 않아 운영 환경에서 사용할 수 없습니다.

## 소개

thinglinks 모바일은 멀티테넌트 IoT 플랫폼 [thinglinks](https://github.com/mqttsnet/thinglinks)의 모바일 클라이언트입니다. iOS와 Android는 각각 네이티브 UI를 사용하고 네트워크, 세션, 사물 모델 로직을 공유합니다. WeChat, Alipay, Douyin 미니 프로그램은 하나의 코드베이스에서 빌드합니다. 색상, 아이콘, 테스트 케이스는 모든 플랫폼이 하나의 원본을 사용합니다.

## 진행 상황

| 내용 | 상태 |
|------|------|
| 프로젝트 골격, 디자인 토큰, 아이콘 | 완료 |
| 네트워크 요청, 오류 처리, 토큰 갱신 | 완료, 단위 테스트 있음 |
| 휴대전화 번호 로그인, 기업, 공간, 방, 구성원 | 모든 플랫폼에서 완료. 로그인, 기업 선택과 전환은 서버에 연결하여 확인함. 기기 화면은 실제 데이터로 확인하지 않음 |
| 플랫폼에서 설정한 메뉴, 중국어와 영어 전환 | 모든 플랫폼에서 완료, 서버에 연결하여 확인함 |
| WeChat 로그인 | 미니 프로그램만 지원, 실제 WeChat 계정으로는 아직 검증하지 않음 |
| 기기 추가, 기기 패널, 기록, 알람 | 화면 미구현 |
| iOS 앱 | 시뮬레이터에서 실행됨, 실제 기기에서는 아직 확인하지 않음 |
| Android 앱 | Android 8과 Android 16 에뮬레이터에서 실행됨, 실제 기기에서는 아직 확인하지 않음 |
| 미니 프로그램 | 세 가지 모두 빌드 가능하며 모의 실행 환경에서 동작을 확인함. 개발자 도구와 실제 기기에서는 확인하지 않았으며 미출시 |

iOS, Android, WeChat 미니 프로그램을 먼저 개발하고 Alipay와 Douyin 미니 프로그램은 이후에 출시합니다. 기능 범위는 [기능 및 권한](docs/app-features-and-permissions.md)(중국어)을 참고하세요.

## 시스템 아키텍처

```mermaid
flowchart LR
    D["design<br/>토큰과 아이콘"] --> I & A & M
    S["shared<br/>Kotlin Multiplatform"] --> I["iOS<br/>SwiftUI"] & A["Android<br/>Jetpack Compose"]
    I & A & M["미니 프로그램<br/>uni-app + Vue 3"] --> G["thinglinks 게이트웨이"]
```

`design/`에서 플랫폼별 네이티브 리소스를 생성합니다. `contracts/`의 테스트 케이스는 Kotlin 공유 로직과 미니 프로그램이 함께 실행하여 동작을 일치시킵니다.

## 기술 스택

| 플랫폼 | 기술 | 최소 버전 |
|------|------|------|
| iOS | Swift 6, SwiftUI | iOS 17 |
| Android | Kotlin, Jetpack Compose, Material 3 | Android 8.0 (API 26) |
| 공유 로직 | Kotlin Multiplatform, Ktor, kotlinx.serialization, SKIE | — |
| 미니 프로그램 | uni-app, Vue 3, TypeScript, Pinia, TanStack Query, UnoCSS | 각 플랫폼 요구 사항에 따름 |

## 빠른 시작

### 필수 조건

| 개발 대상 | 필요한 도구 |
|------|------|
| iOS | macOS, Xcode (확인된 버전 27.3), JDK 17+ |
| Android | Android Studio, Android SDK 37, JDK 17+ |
| 미니 프로그램 | Node.js 22.22.2+, pnpm 12, 해당 플랫폼의 개발자 도구 |
| 아이콘과 토큰 | Node.js 22.22.2+, pnpm 12 |

먼저 [thinglinks 서버](https://github.com/mqttsnet/thinglinks)를 시작하세요. 클라이언트는 기본적으로 로컬 게이트웨이 `http://127.0.0.1:18760/api`에 연결하며, Android 에뮬레이터는 `http://10.0.2.2:18760/api`로 같은 주소에 접근합니다. 서버가 없어도 실행할 수 있으며 로그인하지 않은 화면이 표시됩니다.

```bash
git clone https://github.com/mqttsnet/thinglinks-mobile.git
```

### iOS

Xcode에서 프로젝트를 열고 `ThingLinks` 스킴을 실행합니다. 첫 빌드에서는 Kotlin 도구 체인을 내려받으므로 시간이 더 걸립니다.

```bash
open app/iosApp/ThingLinks.xcodeproj
```

### Android

Android Studio에서 `app/`을 열어 `androidApp`을 실행하거나 명령줄에서 빌드합니다. Android SDK가 없으면 Android 모듈은 자동으로 제외됩니다.

```bash
cd app && ./gradlew :androidApp:assembleDevDebug
```

### 미니 프로그램

```bash
cd miniprogram && pnpm install
```

```bash
pnpm dev:weixin
```

그런 다음 WeChat 개발자 도구에서 `miniprogram/dist/dev/mp-weixin`을 엽니다. Alipay와 Douyin은 `pnpm dev:alipay`, `pnpm dev:douyin`을 사용합니다. `pnpm dev:h5`는 브라우저 미리 보기 전용입니다.

### 설정

자신의 설정은 다음 파일에 작성합니다. 이 파일들은 Git에 커밋되지 않습니다.

| 개발 대상 | 파일 | 설정 항목 |
|------|------|------|
| iOS | `app/iosApp/Config/Dev.local.xcconfig` | `TL_BASE_URL`, `TL_CLIENT_ID`, `TL_CLIENT_SECRET`, `DEVELOPMENT_TEAM` |
| Android | `app/local.properties` | `thinglinks.dev.baseUrl`, `thinglinks.dev.clientId`, `thinglinks.dev.clientSecret` |
| 미니 프로그램 | `miniprogram/env/.env.dev.local` | `VITE_BASE_URL`, `VITE_CLIENT_ID`, `VITE_CLIENT_SECRET`, `TL_WEIXIN_APPID`, `TL_DOUYIN_APPID` |

클라이언트 ID와 시크릿은 서버의 `def_client` 테이블 레코드와 일치해야 합니다. 앱에 함께 포함되므로 기밀 정보로 취급할 수 없습니다. 로컬 개발 주소를 제외한 서버 주소는 HTTPS를 사용해야 합니다. `.xcconfig` 파일에서는 `//`를 `/$()/`로 작성합니다.

위 파일은 개발 환경용이며, 없어도 빌드됩니다. 테스트 및 운영 환경은 [환경 설정](docs/foundation/environments.md)(중국어)을 참고하세요.

### 아이콘과 디자인 토큰

`design/`의 원본을 수정한 뒤 다시 생성하고, 생성된 파일도 함께 커밋하세요.

```bash
cd design && pnpm install && pnpm build
```

### 테스트

```bash
cd app && ./gradlew :shared:jvmTest
```

```bash
cd miniprogram && pnpm test && pnpm type-check
```

```bash
cd design && pnpm test && pnpm check
```

## 프로젝트 구조

```text
thinglinks-mobile/
├── app/                 네이티브 앱(Gradle 루트)
│   ├── shared/          Kotlin Multiplatform 공유 로직
│   ├── iosApp/          iOS 앱
│   ├── androidApp/      Android 진입점
│   └── android/         Android core 및 feature 모듈
├── miniprogram/         WeChat, Alipay, Douyin 미니 프로그램
├── design/              디자인 토큰과 아이콘 원본
├── contracts/           모든 플랫폼이 공유하는 테스트 케이스
├── docs/                개발 규칙, 컴포넌트 목록
├── licenses/            서드파티 구성 요소와 라이선스
└── scripts/             저장소 검사 스크립트
```

## 문서

- [개발 규칙](docs/CONVENTIONS.md)(중국어) — 구조, 컴포넌트, 아이콘, 토큰, 라이선스
- [컴포넌트 목록](docs/components.md)(중국어) — 컴포넌트와 플랫폼별 진행 상황
- [기능 및 권한](docs/app-features-and-permissions.md)(중국어) — 개발 중인 기능과 권한 판단 방식
- [로그인 API](docs/app-login-api.md)(중국어)
- [기반 기능](docs/foundation/README.md)(중국어) — 환경, 개인정보 동의, 로그, 네트워크, 캐시, 링크 등
- [디자인 토큰, 아이콘, 일러스트](design/README.md)(중국어)
- [플랫폼 공식 문서](https://mqttsnet.yuque.com/trgbro/thinglinks)(중국어) — 서버 배포와 사용 방법
- [변경 이력](CHANGELOG.md)(중국어)

## 사용 및 라이선스

thinglinks 모바일은 [Apache License 2.0](LICENSE)으로 제공되며 thinglinks 1.5.0 오픈 소스 에디션과 같은 라이선스입니다. 완전한 오픈 소스이며 이 클라이언트의 상용 에디션은 없고 라이선스 키도 필요하지 않습니다. 상업적 용도를 포함하여 사용, 수정, 배포할 수 있습니다.

Apache License 2.0에 따라 배포할 때는 다음을 지켜야 합니다.

- LICENSE와 NOTICE를 함께 제공합니다.
- 소스 코드의 저작권, 작성자 및 귀속 고지를 유지합니다.
- 수정한 파일에는 수정 사실을 표시합니다.

Apache License 2.0은 상표 사용 권리를 부여하지 않습니다. 직접 빌드한 앱을 공개하기 전에 앱 이름, 아이콘, 앱 식별자를 변경하세요. 자세한 내용은 [브랜드 사용](TRADEMARKS.md)을 참고하세요.

[Apache License 2.0](LICENSE) · [구성 요소 라이선스](licenses/README.md) · [브랜드 사용](TRADEMARKS.md)

## Star 히스토리

<a href="https://star-history.com/#mqttsnet/thinglinks-mobile&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date" />
  </picture>
</a>

## 기여자

이 프로젝트에 기여해주신 모든 분들께 감사드립니다!

<a href="https://github.com/mqttsnet/thinglinks-mobile/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=mqttsnet/thinglinks-mobile&max=100&columns=12" alt="Contributors" />
</a>

기여에 참여하고 싶으시다면 [기여자 가이드](CONTRIBUTING.md)와 [행동 강령](CODE_OF_CONDUCT.md)을 확인해주세요.

## 연락처

- 이슈 보고: [GitHub Issues](https://github.com/mqttsnet/thinglinks-mobile/issues)
- 풀 리퀘스트: [GitHub PRs](https://github.com/mqttsnet/thinglinks-mobile/pulls)
- 보안: [보안 정책](.github/SECURITY.md)
- 비즈니스 협력: [mqttsnet@163.com](mailto:mqttsnet@163.com)
- 추가 지원: [지원 안내](SUPPORT.md)

> **안내:** 모바일 클라이언트의 버그 보고, 기능 요청, 기술 토론을 위한 **유일한 공식 채널**은 [GitHub Issues](https://github.com/mqttsnet/thinglinks-mobile/issues)입니다. 서버와 관리 콘솔의 문제는 [메인 저장소](https://github.com/mqttsnet/thinglinks/issues)에 보고해주세요.

<table>
  <tr>
    <td align="center">
      <img src="docs/images/wechat-mp.png" width="200" alt="WeChat: MqttsNet"><br>
      <sub>WeChat: MqttsNet</sub>
    </td>
  </tr>
</table>

## 감사의 글

- [thinglinks](https://github.com/mqttsnet/thinglinks) — 이 클라이언트가 연결하는 IoT 플랫폼
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html), [Ktor](https://ktor.io/), [SKIE](https://skie.touchlab.co/) — iOS와 Android의 공유 로직
- [uni-app](https://github.com/dcloudio/uni-app), [TanStack Query](https://tanstack.com/query) — 미니 프로그램 기반
- [Now in Android](https://github.com/android/nowinandroid), [Home Assistant](https://github.com/home-assistant/iOS), [Confetti](https://github.com/joreilly/Confetti) — 프로젝트 구조 참고

## 법적 고지

[Apache License 2.0](LICENSE) · [NOTICE](NOTICE) · [구성 요소 라이선스](licenses/README.md) · [변경 이력](CHANGELOG.md)

---

<div align="center">

Copyright &copy; 2019-present [MqttsNet](https://mqttsnet.com). All rights reserved.

</div>
