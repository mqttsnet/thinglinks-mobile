<div align="center">

[![MQTTSNET Logo](./docs/images/logo.png)](https://mqttsnet.com)

</div>

## Contributor Guide [中文贡献者指南](#贡献者指南)

Contributions of every size are welcome, from fixing a typo to building a component. By taking part you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

### Ways to contribute

- **Code**: implement components and features, or fix bugs
- **Tests**: add cases to `contracts/cases`, or unit tests
- **Design**: icons and design tokens in `design/`
- **Docs**: improve the README and guides, or their translations
- **Feedback**: report problems and suggest improvements in [Issues](https://github.com/mqttsnet/thinglinks-mobile/issues)

Server and web console contributions go to the [main repository](https://github.com/mqttsnet/thinglinks). Report security problems privately, see the [security policy](.github/SECURITY.md).

### Before you start

1. Check [existing issues](https://github.com/mqttsnet/thinglinks-mobile/issues). For a new feature or a large change, open an issue first so the approach can be agreed on.
2. Set up the project with the [Quick Start](README.md#quick-start).
3. Read the [engineering conventions](docs/CONVENTIONS.md) (Chinese). They cover layout, components, icons, tokens and licensing.

### Submit a pull request

1. Fork the repository. Clear “Copy the `main` branch only” so that your fork includes `dev`. Then clone it:

   ```bash
   git clone https://github.com/${YOUR_USERNAME}/thinglinks-mobile.git
   ```

2. Enable the commit message check:

   ```bash
   git config core.hooksPath .githooks
   ```

3. Create a branch from `dev`, named `feature/...` or `fix/...`:

   ```bash
   git checkout -b feature/device-card origin/dev
   ```

4. Make your change and run the checks for the parts you touched:

   | Changed | Run |
   | --- | --- |
   | `design/` | `cd design && pnpm install && pnpm build && pnpm test && pnpm check` |
   | `app/shared/`, `contracts/` | `cd app && ./gradlew :shared:jvmTest` |
   | `app/iosApp/` | Build the `ThingLinks` scheme in Xcode |
   | `app/android/`, `app/androidApp/` | `cd app && ./gradlew :androidApp:assembleDevDebug` |
   | `miniprogram/`, `contracts/` | `cd miniprogram && pnpm test && pnpm type-check && pnpm build:weixin && pnpm build:alipay && pnpm build:douyin` |
   | Documents | `node scripts/check-docs.mjs` |
   | npm dependencies | `cd miniprogram && node ../scripts/check-licenses.mjs` |

5. Commit with a message in the form `type(scope): description`:

   ```text
   feat(device): 支持命令超时提示
   fix(ios): correct the tab bar tint
   ```

   Types: `feat`, `fix`, `perf`, `style`, `docs`, `test`, `refactor`, `build`, `ci`, `chore`, `revert`. The scope is a feature name, or `ios`, `android`, `mp`, `design`, `shared`.

6. Push the branch and open a pull request against `dev`. Keep one topic per pull request. When an interface changes, update every platform in the same pull request.

CI checks the parts you changed. If a reviewer asks for changes, push new commits to the same branch.

### Contribution licensing

Contributions are accepted under the [Apache License 2.0](LICENSE) (Section 5). Submit only work you are entitled to contribute. Do not add a license header to your own files. Keep existing notices in imported files, and record the source, version and license of imported code, icons, images and fonts in [licenses/README.md](licenses/README.md). Do not copy code from GPL or AGPL projects.

<br>

------

<br>

## 贡献者指南

欢迎各种大小的贡献，从修正错别字到实现一个组件都可以。参与即表示同意遵守[行为准则](CODE_OF_CONDUCT.md)。

### 贡献方式

- **代码**：实现组件和功能，修复问题
- **测试**：给 `contracts/cases` 补用例，或补单元测试
- **设计**：`design/` 里的图标和设计变量
- **文档**：完善 README、指南和各语言翻译
- **反馈**：在 [Issues](https://github.com/mqttsnet/thinglinks-mobile/issues) 报告问题、提出建议

服务端和管理后台的贡献请提交到[主仓](https://github.com/mqttsnet/thinglinks)。安全漏洞请按[安全策略](.github/SECURITY.md)私下报告。

### 开始之前

1. 先看[已有 Issue](https://github.com/mqttsnet/thinglinks-mobile/issues)。新功能或较大的改动，请先开 Issue 商定做法。
2. 按[快速开始](README.zh-CN.md#快速开始)把工程运行起来。
3. 阅读[工程规范](docs/CONVENTIONS.md)，其中约定了目录、组件、图标、设计变量和协议。

### 提交 Pull Request

1. Fork 本仓库，并取消勾选“Copy the `main` branch only”，这样才会包含 `dev` 分支。再克隆到本地：

   ```bash
   git clone https://github.com/${YOUR_USERNAME}/thinglinks-mobile.git
   ```

2. 启用提交信息检查：

   ```bash
   git config core.hooksPath .githooks
   ```

3. 从 `dev` 拉出分支，命名为 `feature/...` 或 `fix/...`：

   ```bash
   git checkout -b feature/device-card origin/dev
   ```

4. 完成修改，并运行所改部分的检查：

   | 改动 | 运行 |
   | --- | --- |
   | `design/` | `cd design && pnpm install && pnpm build && pnpm test && pnpm check` |
   | `app/shared/`、`contracts/` | `cd app && ./gradlew :shared:jvmTest` |
   | `app/iosApp/` | 在 Xcode 里构建 `ThingLinks` scheme |
   | `app/android/`、`app/androidApp/` | `cd app && ./gradlew :androidApp:assembleDevDebug` |
   | `miniprogram/`、`contracts/` | `cd miniprogram && pnpm test && pnpm type-check && pnpm build:weixin && pnpm build:alipay && pnpm build:douyin` |
   | 文档 | `node scripts/check-docs.mjs` |
   | npm 依赖 | `cd miniprogram && node ../scripts/check-licenses.mjs` |

5. 提交信息写成 `类型(范围): 说明`：

   ```text
   feat(device): 支持命令超时提示
   fix(ios): 修正标签栏颜色
   ```

   类型有 `feat`、`fix`、`perf`、`style`、`docs`、`test`、`refactor`、`build`、`ci`、`chore`、`revert`。范围写业务名，或 `ios`、`android`、`mp`、`design`、`shared`。

6. 推送分支，向 `dev` 发起 PR。一个 PR 只做一件事；改接口时，各端在同一个 PR 里一起改。

CI 会检查改动涉及的部分。评审提出修改意见后，在原分支继续提交即可。

### 贡献许可

贡献按 [Apache License 2.0](LICENSE) 第 5 条接受。请只提交你有权贡献的内容。自己写的文件不加协议头；引入的文件保留原有声明，并把代码、图标、图片、字体的来源、版本和协议登记到 [licenses/README.md](licenses/README.md)。不要复制 GPL、AGPL 项目的代码。
