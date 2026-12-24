<div align="center">

<a href="https://mqttsnet.com"><img src="./docs/images/logo.png" alt="thinglinks" width="200"></a>

# thinglinks モバイル

**thinglinks IoT プラットフォームのオープンソース・モバイルクライアント — iOS · Android · ミニプログラム**

[English](README.md) | [简体中文](README.zh-CN.md) | 日本語 | [한국어](README.ko.md)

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

> **開発中です。** モバイルクライアントを全面的に書き直しています。ログイン、テナントの選択と切り替え、メニュー、言語の切り替えは、サーバーに接続して動作を確認済みです。iOS と Android はシミュレーター、ミニプログラムは模擬実行環境で確認しました。実機、ミニプログラムの開発者ツール、アプリストア、本番環境では未検証のため、本番環境では使用できません。

## 概要

thinglinks モバイルは、マルチテナント IoT プラットフォーム [thinglinks](https://github.com/mqttsnet/thinglinks) のモバイルクライアントです。iOS と Android はそれぞれネイティブ UI を持ち、通信、セッション、Thing Model のロジックを共有します。WeChat、Alipay、Douyin のミニプログラムは 1 つのコードベースからビルドします。色、アイコン、テストケースは全プラットフォームで 1 か所にまとめて管理します。

## 進捗

| 内容 | 状況 |
|------|------|
| プロジェクトの骨組み、デザイントークン、アイコン | 完了 |
| 通信、エラー処理、トークンの更新 | 完了。単体テストあり |
| 電話番号でのログイン、企業、スペース、部屋、メンバー | 全プラットフォームで完了。ログイン、企業の選択と切り替えはサーバーに接続して確認済み。デバイスの画面は実データでは未検証 |
| プラットフォームで設定したメニュー、中国語と英語の切り替え | 全プラットフォームで完了。サーバーに接続して確認済み |
| WeChat ログイン | ミニプログラムのみ対応。実際の WeChat アカウントでは未検証 |
| デバイスの追加、デバイスパネル、履歴、アラーム | 画面は未実装 |
| iOS アプリ | シミュレーターで動作。実機では未検証 |
| Android アプリ | Android 8 と Android 16 のエミュレーターで動作。実機では未検証 |
| ミニプログラム | 3 つともビルド可能で、模擬実行環境で動作を確認済み。開発者ツールと実機では未検証、未公開 |

iOS、Android、WeChat ミニプログラムを先に開発し、Alipay と Douyin のミニプログラムは後から公開します。機能の範囲は[機能と権限](docs/app-features-and-permissions.md)（中国語）を参照してください。

## システムアーキテクチャ

```mermaid
flowchart LR
    D["design<br/>トークンとアイコン"] --> I & A & M
    S["shared<br/>Kotlin Multiplatform"] --> I["iOS<br/>SwiftUI"] & A["Android<br/>Jetpack Compose"]
    I & A & M["ミニプログラム<br/>uni-app + Vue 3"] --> G["thinglinks ゲートウェイ"]
```

`design/` から各プラットフォーム向けのネイティブリソースを生成します。`contracts/` のテストケースは Kotlin の共有ロジックとミニプログラムの両方で実行し、動作を一致させます。

## 技術スタック

| プラットフォーム | 技術 | 最低バージョン |
|------|------|------|
| iOS | Swift 6, SwiftUI | iOS 17 |
| Android | Kotlin, Jetpack Compose, Material 3 | Android 8.0 (API 26) |
| 共有ロジック | Kotlin Multiplatform, Ktor, kotlinx.serialization, SKIE | — |
| ミニプログラム | uni-app, Vue 3, TypeScript, Pinia, TanStack Query, UnoCSS | 各プラットフォームの要件に準拠 |

## クイックスタート

### 必要条件

| 開発対象 | 必要なもの |
|------|------|
| iOS | macOS, Xcode (確認済み 27.3), JDK 17+ |
| Android | Android Studio, Android SDK 37, JDK 17+ |
| ミニプログラム | Node.js 22.22.2+, pnpm 12, 対象プラットフォームの開発者ツール |
| アイコンとトークン | Node.js 22.22.2+, pnpm 12 |

先に [thinglinks サーバー](https://github.com/mqttsnet/thinglinks)を起動してください。クライアントは既定でローカルのゲートウェイ `http://127.0.0.1:18760/api` に接続します。Android エミュレータは `http://10.0.2.2:18760/api` から同じアドレスにアクセスします。サーバーがなくても起動でき、未ログインの画面が表示されます。

```bash
git clone https://github.com/mqttsnet/thinglinks-mobile.git
```

### iOS

Xcode でプロジェクトを開き、`ThingLinks` スキームを実行します。初回のビルドでは Kotlin ツールチェーンをダウンロードするため、時間がかかります。

```bash
open app/iosApp/ThingLinks.xcodeproj
```

### Android

Android Studio で `app/` を開いて `androidApp` を実行するか、コマンドラインでビルドします。Android SDK が見つからない場合、Android モジュールは自動的に除外されます。

```bash
cd app && ./gradlew :androidApp:assembleDevDebug
```

### ミニプログラム

```bash
cd miniprogram && pnpm install
```

```bash
pnpm dev:weixin
```

次に WeChat 開発者ツールで `miniprogram/dist/dev/mp-weixin` を開きます。Alipay と Douyin では `pnpm dev:alipay`、`pnpm dev:douyin` を使用します。`pnpm dev:h5` はブラウザでのプレビュー専用です。

### 設定

独自の設定は次のファイルに記述します。これらは Git の管理対象外です。

| 開発対象 | ファイル | 設定項目 |
|------|------|------|
| iOS | `app/iosApp/Config/Dev.local.xcconfig` | `TL_BASE_URL`, `TL_CLIENT_ID`, `TL_CLIENT_SECRET`, `DEVELOPMENT_TEAM` |
| Android | `app/local.properties` | `thinglinks.dev.baseUrl`, `thinglinks.dev.clientId`, `thinglinks.dev.clientSecret` |
| ミニプログラム | `miniprogram/env/.env.dev.local` | `VITE_BASE_URL`, `VITE_CLIENT_ID`, `VITE_CLIENT_SECRET`, `TL_WEIXIN_APPID`, `TL_DOUYIN_APPID` |

クライアント ID とシークレットは、サーバーの `def_client` テーブルのレコードと一致させてください。アプリに同梱されるため、機密情報として扱うことはできません。ローカル開発用以外のアドレスには HTTPS が必要です。`.xcconfig` ファイルでは `//` を `/$()/` と記述します。

これらは開発環境用で、なくてもビルドできます。テスト環境と本番環境は[環境の切り替え](docs/foundation/environments.md)（中国語）を参照してください。

### アイコンとデザイントークン

`design/` のソースを編集して再生成し、生成されたファイルも一緒にコミットしてください。

```bash
cd design && pnpm install && pnpm build
```

### テスト

```bash
cd app && ./gradlew :shared:jvmTest
```

```bash
cd miniprogram && pnpm test && pnpm type-check
```

```bash
cd design && pnpm test && pnpm check
```

## プロジェクト構成

```text
thinglinks-mobile/
├── app/                 ネイティブアプリ（Gradle ルート）
│   ├── shared/          Kotlin Multiplatform 共有ロジック
│   ├── iosApp/          iOS アプリ
│   ├── androidApp/      Android エントリーポイント
│   └── android/         Android の core / feature モジュール
├── miniprogram/         WeChat、Alipay、Douyin ミニプログラム
├── design/              デザイントークンとアイコンのソース
├── contracts/           全プラットフォーム共通のテストケース
├── docs/                開発規約、コンポーネント一覧
├── licenses/            サードパーティとライセンス
└── scripts/             リポジトリのチェック
```

## ドキュメント

- [開発規約](docs/CONVENTIONS.md)（中国語）— 構成、コンポーネント、アイコン、トークン、ライセンス
- [コンポーネント一覧](docs/components.md)（中国語）— コンポーネントと各プラットフォームの進捗
- [機能と権限](docs/app-features-and-permissions.md)（中国語）— 開発中の機能と権限の判定方法
- [ログイン API](docs/app-login-api.md)（中国語）
- [基盤機能](docs/foundation/README.md)（中国語）— 環境、プライバシー同意、ログ、通信、キャッシュ、リンクなど
- [デザイントークン、アイコン、イラスト](design/README.md)（中国語）
- [プラットフォームの公式ドキュメント](https://mqttsnet.yuque.com/trgbro/thinglinks)（中国語）— サーバーの導入と利用方法
- [変更履歴](CHANGELOG.md)（中国語）

## 利用とライセンス

thinglinks モバイルは [Apache License 2.0](LICENSE) で提供され、thinglinks 1.5.0 オープンソース版と同じライセンスです。すべてオープンソースで、このクライアントに商用版はなく、ライセンスキーも不要です。商用利用を含め、使用、変更、配布ができます。

Apache License 2.0 に基づいて配布する場合は、次の点を守ってください。

- LICENSE と NOTICE を同梱すること。
- ソースコード中の著作権表示、作者表示、帰属表示を保持すること。
- 変更したファイルに変更した旨を記載すること。

Apache License 2.0 は商標の使用を許諾しません。独自のビルドを公開する前に、アプリ名、アイコン、アプリ識別子を変更してください。詳しくは[ブランド利用](TRADEMARKS.md)をご覧ください。

[Apache License 2.0](LICENSE) · [コンポーネント別ライセンス](licenses/README.md) · [ブランド利用](TRADEMARKS.md)

## Star 推移

<a href="https://star-history.com/#mqttsnet/thinglinks-mobile&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=mqttsnet/thinglinks-mobile&type=Date" />
  </picture>
</a>

## コントリビューター

このプロジェクトに貢献してくださった皆様に感謝します！

<a href="https://github.com/mqttsnet/thinglinks-mobile/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=mqttsnet/thinglinks-mobile&max=100&columns=12" alt="Contributors" />
</a>

貢献に参加しませんか？[コントリビューターガイド](CONTRIBUTING.md)と[行動規範](CODE_OF_CONDUCT.md)をご覧ください。

## お問い合わせ

- 問題報告：[GitHub Issues](https://github.com/mqttsnet/thinglinks-mobile/issues)
- プルリクエスト：[GitHub PRs](https://github.com/mqttsnet/thinglinks-mobile/pulls)
- セキュリティ：[セキュリティポリシー](.github/SECURITY.md)
- ビジネス協力：[mqttsnet@163.com](mailto:mqttsnet@163.com)
- その他のサポート：[サポート](SUPPORT.md)

> **注意：** モバイルクライアントに関するバグ報告、機能リクエスト、技術的な議論の**唯一の公式チャネル**は [GitHub Issues](https://github.com/mqttsnet/thinglinks-mobile/issues) です。サーバーと管理コンソールの問題は[メインリポジトリ](https://github.com/mqttsnet/thinglinks/issues)に報告してください。

<table>
  <tr>
    <td align="center">
      <img src="docs/images/wechat-mp.png" width="200" alt="WeChat: MqttsNet"><br>
      <sub>WeChat: MqttsNet</sub>
    </td>
  </tr>
</table>

## 謝辞

- [thinglinks](https://github.com/mqttsnet/thinglinks) — このクライアントが接続する IoT プラットフォーム
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html), [Ktor](https://ktor.io/), [SKIE](https://skie.touchlab.co/) — iOS と Android の共有ロジック
- [uni-app](https://github.com/dcloudio/uni-app), [TanStack Query](https://tanstack.com/query) — ミニプログラムの基盤
- [Now in Android](https://github.com/android/nowinandroid), [Home Assistant](https://github.com/home-assistant/iOS), [Confetti](https://github.com/joreilly/Confetti) — プロジェクト構成の参考

## 法的表示

[Apache License 2.0](LICENSE) · [NOTICE](NOTICE) · [コンポーネント別ライセンス](licenses/README.md) · [変更履歴](CHANGELOG.md)

---

<div align="center">

Copyright &copy; 2019-present [MqttsNet](https://mqttsnet.com). All rights reserved.

</div>
