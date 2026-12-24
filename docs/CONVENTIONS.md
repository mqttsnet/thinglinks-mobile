# thinglinks Mobile 工程规范

本规范约定目录、组件、图标、设计变量、升级方式和协议，适用于 iOS、安卓和三家小程序。

> **状态**：工程骨架已按本规范搭好。标注“待接入”的目录在用到时再建，不预留空壳。

## 1. 六条原则

1. **一份源头**：颜色、间距、图标、接口定义都只维护一份，各端由脚本生成，不手改生成物。
2. **按业务分目录**：先分业务，再分类型。找“告警”时，只需要打开一个文件夹。
3. **单向依赖**：页面 → 业务组件 → 基础组件 → 设计变量，不能反过来，也不能跨业务互相引用。
4. **优先用系统组件**：只有需要统一样式或补充行为时才封装，不做只改名字的包装。
5. **三端同名**：同一个组件在各端名称、参数、状态一致，说一个名字大家都知道是哪个。
6. **设备页是配置，不是代码**：新增产品不新增页面，见第 5 节。

## 2. 目录结构

```text
thinglinks-mobile/
├── app/                        原生 App（Gradle 根目录）
│   ├── shared/                 KMP 共享逻辑，不含任何界面
│   ├── androidApp/             安卓入口
│   ├── android/                安卓模块：core/*、feature/*
│   └── iosApp/                 iOS 工程
├── miniprogram/                uni-app：微信、支付宝、抖音小程序
├── design/                     设计源头，三端共用
│   ├── tokens/                 设计变量 JSON
│   ├── icons/                  图标 SVG
│   ├── illustrations/          插图 SVG
│   ├── brand/                  项目标志
│   └── build.mjs               生成三端资源的脚本
├── contracts/                  共用测试用例和 App 资源清单，接口定义快照（待接入）
├── locales/                    三端共用的中英文文案
├── docs/                       工程规范、组件登记、功能与权限、登录接口、文档图片；foundation/ 是底层能力的用法
├── licenses/                   第三方组件及协议清单
├── scripts/                    仓库级脚本，不依赖第三方包
├── .github/                    CI、Issue 和 PR 模板、安全策略
├── .githooks/                  提交信息检查
└── LICENSE · NOTICE · TRADEMARKS · README · CONTRIBUTING · CODE_OF_CONDUCT · SUPPORT · CHANGELOG
```

- `app/` 和 `miniprogram/` 互不引用，只通过 `design/` 和 `contracts/` 对齐。
- 仓库根目录不放业务代码，也不放公共依赖。
- 新增顶层目录要先在这里登记。

### 2.1 共享逻辑 `app/shared`

```text
shared/src/commonMain/kotlin/com/mqttsnet/thinglinks/
├── core/
│   ├── network/        请求、错误码、令牌刷新
│   ├── session/        登录态、当前企业
│   ├── data/           缓存、分页
│   ├── realtime/       实时数据
│   ├── log/            日志、崩溃、埋点
│   ├── startup/        隐私同意和初始化
│   └── model/          通用数据类型
└── feature/
    ├── access/         菜单、按钮和空间权限
    ├── auth/           登录
    ├── tenant/         企业
    ├── user/           个人资料
    ├── space/          空间、成员、邀请
    ├── open/           扫码、链接、通知要打开的目标
    ├── push/           推送登记
    ├── version/        版本更新
    └── panel/          物模型和设备面板
```

平台差异（安全存储、扫码、蓝牙、录音）在 `commonMain` 定义接口，由两端实现。

底层能力怎么用、怎么扩展、没有配置时会怎样，见 [docs/foundation](foundation/README.md)。

安卓直接使用共享模块的 JVM 版本，所以这里不引入安卓插件，也不能依赖安卓 SDK。没装安卓 SDK 时，Gradle 会自动跳过安卓模块。

### 2.2 iOS `app/iosApp`

```text
iosApp/
├── App/                        入口、依赖装配、导航
├── DesignSystem/               本地 Swift Package
│   └── Sources/
│       ├── Generated/          颜色、尺寸、图标，由脚本生成
│       ├── Components/         基础组件，一个文件一个组件
│       └── Resources/          基础组件自带的文案
├── UI/                         业务通用组件：DeviceCard、ScreenScaffold，页面加载状态 LoadState
├── Panel/                      设备面板渲染与面板组件
├── Features/
│   └── Home/                   每个业务一个目录
│       ├── HomeScreen.swift
│       ├── HomeModel.swift
│       └── Components/         只有本业务用的组件，用到时再建
├── Platform/                   shared 接口的 iOS 实现
├── Config/                     服务地址、版本号等构建配置
├── Resources/                  App 图标、Localizable.xcstrings、隐私清单
├── Tests/                      单元测试
└── UITests/                    冒烟和无障碍审查，自带只监听本机的模拟服务
```

### 2.3 安卓 `app/android`

```text
android/
├── core/designsystem/          基础组件 + 生成的主题和图标
├── core/ui/                    业务通用组件
├── core/panel/                 设备面板渲染与面板组件
├── core/push/                  通知渠道、推送通道的选择
├── core/strings/               文案，由脚本生成
├── core/platform/              shared 接口的安卓实现
├── core/testing/               测试共用：本机假服务端、只跑状态的 Compose，不打进安装包
└── feature/
    └── home/                   每个业务一个 Gradle 模块
        └── HomeScreen.kt · HomeViewModel.kt · components/（用到时再建）
```

`feature` 之间不互相依赖，跳转由 `androidApp` 统一装配。模块先不拆 `api`/`impl`，等编译时间成为问题再拆。

### 2.4 小程序 `miniprogram`

```text
miniprogram/src/
├── design/generated/           生成的变量和图标（`theme.json` 也由脚本生成）
├── locales/                    文案
├── components/                 基础组件 tl-*，自动引入
├── ui/                         业务通用组件，请求失败时的状态 load-state
├── panel/                      设备面板渲染与面板组件
├── features/space/             接口、查询、状态、业务私有组件
├── app/                        启动和装配，入口是 install.ts；打开目标、登录态变化、前后台、版本
├── thinglinks.ts               业务接口入口，对应共享逻辑的 `ThingLinks`，页面用 `useThingLinks()` 取
├── navigation.ts               跳转，`navigate('space/device', { id, device })`，写错页面或参数时类型检查不通过
├── pages/                      主包页面，只做组装
├── pages-space/ …              分包，按业务拆
├── platform/                   登录、扫码、录音等差异
└── core/                       请求、登录态、取文案
```

- `#ifdef` 条件编译**只允许出现在 `platform/`**。
- 查询用 `queryOptions` 加统一的键，写操作用 `refreshes` 说明要刷新什么；空间不存在这类错误在 `app/query-client.ts` 统一处理，页面不用管。
- 开关、滑块、分段选择不用 `defineModel`：小程序里它会先改自己的值，外面不同意时退不回去。
- 页面标题用 `usePageTitle(() => t('键'))`，不写在 `definePage` 里，否则切换语言后不会变。
- 标签栏是自己画的 `tl-tab-bar`，由 `app/menu-pages.ts` 按平台菜单生成；平台自带的在 `pages.config.ts` 里关掉了。
- Pinia 停在 2.1.7：更新的版本要求 Vue 3.5，在 uni-app 的 3.4 上类型会悄悄变成 `any`。
- 页面的根用 `screen-scaffold`（标签页用 `tab-scaffold`），字号用 `text-body`、`text-callout` 这套名称，才会跟着用户在微信里设的字号变。写死的字号过不了单元测试。
- 能点的元素写 `role`，微信要的 `aria-role` 由编译时补上，不要自己写。冒烟测试会检查每一屏有没有名称和角色。
- 页面文件只负责取参数和拼组件，超过 200 行说明该拆了。

小程序没有 `window`、`document`、`URL`、`AbortController` 等浏览器对象，H5 和开发者工具里有，只有真机才会报错。`build:*` 会检查产物，用到就构建失败；确认不会执行到的，在 `scripts/check-globals.mjs` 里写明原因。

## 3. 组件分层

| 层级 | 放哪里 | 能依赖 | 例子 |
|---|---|---|---|
| L0 设计变量 | `design/tokens` | 无 | 颜色、间距、圆角、字号、动画 |
| L1 基础组件 | `DesignSystem` / `core/designsystem` / `components` | L0 | 按钮、列表行、开关、弹层、空状态 |
| L2 业务通用组件 | `UI` / `core/ui` / `ui` | L0、L1、共享模型 | 设备卡片、告警级别标签、企业切换器 |
| L3 页面私有组件 | `Features/<业务>/Components` | L0～L2 | 告警处理表单 |
| L4 面板组件 | `Panel` / `core/panel` / `panel` | L0、L1、物模型 | 环形调节、趋势图、数值卡 |

**新组件放哪一层**

1. 系统或组件库自带的能直接用吗？能，就不新建。
2. 只有一个业务用？放 L3。
3. 第二个业务也要用了？提升到 L2，并删掉原来那份。
4. 完全不认识“设备”“告警”这些业务词？才放 L1。
5. 由设备面板配置驱动、绑定物模型属性？放 L4。

不要因为“以后可能会用到”提前放到 L1 或 L2。

## 4. 组件写法

### 4.1 命名

| | iOS | 安卓 | 小程序 |
|---|---|---|---|
| 基础组件 | `TLButton` | `TLButton` | `<tl-button>` |
| 业务组件 | `DeviceCard` | `DeviceCard` | `<device-card>` |
| 面板组件 | `TLPanelDial` | `TLPanelDial` | `<tl-panel-dial>` |
| 页面 | `DeviceListScreen` | `DeviceListScreen` | `pages/devices/index.vue` |
| 页面状态 | `HomeModel` | `HomeViewModel` | `useSpaces` |

只有基础组件和面板组件带 `TL` 前缀。面板组件的名字由类型得来：`dial` 对应 `TLPanelDial`，这样 `switch` 不会和基础组件 `TLSwitch` 重名。

### 4.2 规则

- 一个文件只放一个公开组件，文件名和组件名一致。
- 组件不发请求、不读登录态，数据和事件都由参数传入。
- 不接受任意颜色和字号作为参数，只提供有限的样式选项，例如 `primary`、`danger`。
- 能写进内容区的就用插槽，不要堆布尔参数。超过 8 个参数时先考虑拆分。

### 4.3 完成标准

- [ ] 默认、按下、禁用、加载、错误状态齐全
- [ ] 浅色和深色都正确
- [ ] 系统字号调到最大不截断、不重叠
- [ ] 可点击区域不小于 44pt（iOS）/ 48dp（安卓）
- [ ] 有无障碍名称，不只靠颜色区分状态
- [ ] 开启“减少动态效果”时没有大幅位移动画
- [ ] iOS 有 `#Preview`，安卓有 `@Preview`
- [ ] 三端名称、参数一致，已登记到 `docs/components.md`

## 5. 设备面板组件

不同产品的页面不一样，靠的是“配置 + 面板组件”，不是给每个产品写页面。组件清单和进度见[组件登记](components.md#面板组件)。

**组件**

- 每个组件写明：类型、可绑定的数据、可选尺寸、从哪个能力版本开始支持。能力版本是三端含义一致的整数，和 App 版本号分开。
- 类型一经发布，不改名、不改含义、不删除。要改含义就新增一个类型。
- 组件只负责显示和交互。取值范围、枚举、写入命令、危险等级都从物模型读取，面板配置里不重复写。

**绑定**

- 属性写成 `服务编码.属性编码`，命令写成 `cmd:服务编码.命令编码`。不同服务里的属性编码可以相同，只写属性编码会认错。
- 物模型和面板都按**设备绑定的产品版本**获取，不能用产品的最新版本。
- 组件收到的最新数据都是文字，缺少或类型不对时显示“—”。下发用 `send(命令, 参数)`，写属性时命令就是属性的写法，参数是 `{属性编码: 新值}`。
- 两个取值只有认得出哪个是开、哪个是关时才用开关，例如 `[ON,OFF]`；否则用选择。
- 没有写入方式的属性一律只读。标记为危险的命令必须弹确认，面板配置不能取消。

**显示不了的时候**

- 不认识某个组件时，依次尝试：配置里指定的替代组件 → 该属性的自动组件 → 不显示，并放进“需要更新 App 的功能”。不能崩溃，也不能留白。
- 面板下载失败或损坏时，先用本地缓存，没有缓存就用自动面板。
- 一个组件出错不影响其他组件。

**尺寸**：`1x1`、`2x1`、`2x2`，手机固定 2 列，按数组顺序排列，不写坐标。

## 6. 图标与图片

### 6.1 SVG 图标

**源文件只有一份**：`design/icons/<名称>.svg`。

| 要求 | 说明 |
|---|---|
| 画布 | `viewBox="0 0 24 24"`，四周留 2 |
| 线条 | 描边 1.75，圆头圆角 |
| 颜色 | 只用 `currentColor`，不写死颜色 |
| 内容 | 不含位图、`<style>`、滤镜、渐变、文字 |
| 命名 | 英文小写加短横线，描述图形而不是用途：`bell`，不叫 `alarm-page-icon` |
| 变体 | 实心加 `-fill`，方向放最后：`chevron-left` |

运行 `design/build.mjs` 后，各端这样用：

| 端 | 生成物 | 用法 |
|---|---|---|
| iOS | Asset Catalog 矢量图 + `TLIcon` 枚举 | `TLIcon.bell.image` |
| 安卓 | VectorDrawable + `TLIcons` | `Icon(painterResource(TLIcons.Bell), …)` |
| 小程序 | UnoCSS 图标类 | `<view class="i-tl-bell" />` |

- 页面里不直接写文件名，也不内联 SVG。
- 颜色由外层文字颜色决定，深色模式不需要第二份图标。
- 抖音小程序的系统导航栏不支持深色，因此抖音端只提供浅色。
- 不使用在线图标字体：断网时会变成方块，小程序还要配置域名。
- 安卓 8 会算错 `z` 之后相对移动的起点，图形错位。脚本把它们改成绝对坐标，源文件不用管。
- 脚本要校验：命名、画布、颜色，以及**安卓产物的颜色不透明**。实测中转换工具曾把黑色转成 `#00FF0000`（全透明），图标直接消失。

### 6.2 其他图片

| 类型 | 格式 | 位置 |
|---|---|---|
| 插画、空状态 | SVG，颜色只用 `class` 指定，深浅色由脚本各生成一份 | `design/illustrations/` |
| 产品图、头像 | 服务端返回，本地只放占位图 | 不进仓库 |
| 照片类素材 | WebP，单张不超过 200 KB | 各端资源目录 |
| App 图标 | iOS 1024 源图；安卓自适应图标前景与背景分开 | 各端资源目录 |
| 第三方标志 | 按对方品牌规范使用，登记到 `licenses/README.md` | `design/brands/`（待接入） |

小程序主包尽量不放位图。

插图用 `TLIllustration.signIn.image`（iOS）、`painterResource(TLIllustrations.SignIn)`（安卓）、`<view class="tl-illustration-sign-in" />`（小程序，要自己写宽高和 `background-size`）。能用的 `class` 见 `design/build.mjs` 的 `ILLUSTRATION_STYLES`；安卓不支持虚线，要画成一段段的线。插图只作装饰，读屏时跳过，意思必须另有文字说明。

## 7. 设计变量

- 源头是 `design/tokens/*.json`，页面和组件里**不允许出现** `#007a6e` 这类写死的颜色，间距和圆角也只用变量。组件自身的固定尺寸（最小高度、图标大小）写在组件里，页面不写。
- 按用途命名，不按颜色命名：用 `text.secondary`，不用 `gray600`。
- 每个颜色必须同时有浅色和深色值，正文对比度不低于 4.5:1。
- iOS 系统控件的强调色 `AccentColor` 也由脚本生成，不要在 Xcode 里改。
- 主色和 PC 端一致，用青绿；珊瑚橙 `accent` 只用于图表和装饰，不能当文字颜色。项目标志保持原来的蓝色，不跟随主题色。

| 源头 | iOS | 安卓 | 小程序 |
|---|---|---|---|
| `color.brand.default` | `Color.brand` | `colors.brand` | `--tl-color-brand` |
| `color.text.secondary` | `Color.textSecondary` | `colors.textSecondary` | `--tl-color-text-secondary` |
| `space.4`（16） | `TLSize.space4` | `TLSize.space4` | `--tl-space-4`（32rpx） |

**生成物提交到仓库**，这样只开发 iOS 或安卓的人不用装 Node。CI 会重新生成一遍，有差异就不通过。

## 8. 代码约定

- 提交前先格式化。iOS：`xcrun swift-format format -i -r app/iosApp`，配置在 `app/iosApp/.swift-format`；Kotlin：`app/gradlew -p app ktlintFormat`，配置在 `.editorconfig`；小程序：`pnpm lint --fix`。CI 会检查。
- 服务端的 ID 一律用字符串，它们超出 JavaScript 能精确表示的整数范围。
- 服务端返回的枚举都要有“未知”分支，新增取值不能让旧版 App 崩溃。
- 每个网络请求页面都要处理加载、空、错误、离线、无权限五种状态。
- 切换企业时清空上一个企业的全部缓存。
- 新增页面或按钮前，先确认它在[功能与权限](app-features-and-permissions.md)里，资源编码、接口缺一项就不开发。
- **权限判断统一放在共享层**：iOS 和安卓用 `client.access`，小程序用 `useAccess()`，两边规则由 `contracts/cases/space-access.json` 约束。页面只问“能不能做这件事”，不写死角色名，也不自己比较空间角色。
- 没有资源权限和空间身份不够时怎么显示，见[功能与权限](app-features-and-permissions.md#权限)。
- 资源编码只维护 `contracts/app-resources.json`，改完运行 `node scripts/generate-resources.mjs` 生成两端常量，代码里不手写编码。
- 请求错误的分类：401 登录失效、403 没有权限、其余看返回体的 `code`。登录前的接口（`/anyTenant/**`）只看 `code`。返回的不是约定的 JSON 时是“服务暂时不可用”，和连不上网络分开。刷新令牌时，服务端只有返回 401 才算拒绝，其他失败都保留登录态。规则见[登录接口清单](app-login-api.md#约定)，由 `contracts/cases/api-client.json` 约束，页面不自己判断 HTTP 状态码。
- 日志不输出令牌、验证码、手机号、设备密钥。
- 文案不写死在代码里，只写在 `locales/strings.json`，中英文各一句，三端由脚本生成，见[多语言](foundation/i18n.md)。键名格式为 `业务.页面.含义`，例如 `device.list.empty`；安卓的资源名不能用点和大写，生成为 `device_list_empty`。共享逻辑里没有给用户看的文字，由两端传入。
- 密钥、证书、内网地址不进仓库。

## 9. 测试

| 类型 | 范围 | 要求 |
|---|---|---|
| 共用用例 | `contracts/cases/*.json` | KMP 和小程序都要跑同一份，保证行为一致。能写成共用用例的，不在两端各写一份 |
| 单元测试 | 令牌刷新、权限、物模型解析；安卓的 ViewModel 和跳转写在各模块 `src/test`，不需要模拟器；iOS 写在 `Tests/` | 修复缺陷先补一个能复现的用例 |
| iOS 界面测试 | `UITests/`：启动到首页、切换语言，以及逐页无障碍审查 | CI 跑冒烟和最大字号的审查，三组审查发布前在本机跑 |
| 安卓界面测试 | `androidApp/src/androidTest`：启动到首页、切换语言，以及约 30 个页面的读屏和大字号检查。新增页面要加进 `AccessibilityTest` | 在 `app/` 运行 `./gradlew :androidApp:connectedDevDebugAndroidTest`，要一台安卓 14 以上的模拟器；会清空开发版应用的数据。装着签名不同的旧包时，一条都不会跑，Gradle 却报成功，要看报告里的条数。还没有放进 CI |
| 小程序冒烟测试 | 构建产物走一遍启动、登录、进首页，三个平台都跑：`pnpm smoke` | 改动小程序后 |
| 截图测试（待接入） | L1、L2、面板组件 | 浅色、深色、大字号各一张 |
| 构建检查 | 三家小程序、iOS、安卓 | 每个 PR 只跑改动涉及的部分 |
| 生成物、资源编码、文档链接、npm 依赖协议 | `pnpm check`、`scripts/generate-resources.mjs --check`、`scripts/check-docs.mjs`、`scripts/check-version.mjs`、`scripts/check-licenses.mjs`、`scripts/generate-licenses.mjs --check` | CI 自动检查 |

## 10. 分支、提交与发布

- 分支从 `dev` 拉出，命名 `feature/…`、`fix/…`。
- 提交信息格式：`feat(device): 支持命令超时提示`，由 `scripts/check-commit-msg.mjs` 检查，CI 也会跑。范围写业务名，或 `ios`、`android`、`mp`、`design`、`shared`。
- 提交前看一遍改动：没有用到的文件、临时产物、重复的资源不提交；方案定下来才提交，只写结论，不写推演过程。
- 一个 PR 只做一件事；改接口时三端在同一个 PR 里一起改。
- iOS、安卓、小程序的版本号和应用名称始终相同，由 `scripts/check-version.mjs` 检查。标签分开：`app-v1.2.0`、`mp-v1.2.0`；只发布其中一端时，另一端跳过这个版本号。
- 面向用户的改动写进 `CHANGELOG.md`。
- 小程序第 1 期只上线微信，支付宝和抖音第 2 期上线。CI 从现在起就构建三家，避免以后才发现不兼容。

## 11. 依赖与升级

**已实测的版本组合**

| 部分 | 版本 | 升级时注意 |
|---|---|---|
| Kotlin | 2.5.0 | 先查官方兼容表，再决定 Gradle、AGP、Xcode |
| Gradle | 9.8.1 | Kotlin 2.5.0 支持的最高版本 |
| Ktor / SKIE | 3.6.3 / 0.10.17 | SKIE 常晚于 Kotlin 新版，它不支持就先别升 Kotlin |
| uni-app | 5.39 | Vue 3.4.21 和 Vite 5.2.8 由它锁定，不能单独升级 |

安卓端用 AGP 9.4.1、Compose BOM 2026.12.00，编译 API 不能低于 37.1，否则无法打包。

**最低系统版本**：iOS 17、安卓 8（API 26）。提高最低版本属于不兼容改动，要在 `CHANGELOG.md` 里提前一个版本说明。

**升级规则**
- 版本集中管理：Gradle 用 `libs.versions.toml`，小程序用固定版本号，不写 `^`。
- 每季度统一升级一次；安全修复随时升。一个 PR 只升一组相关依赖。
- 不使用测试版，除非没有稳定版可选，并在 PR 里说明原因。
- 新增依赖要说明：解决什么问题、最近是否还在维护、协议是否允许（第 12 节）、增加多少体积。

## 12. 协议

本项目采用 Apache License 2.0，与 thinglinks 1.5.0 开源版一致。根目录 `LICENSE` 是标准全文，不改动、不附加条款。

### 12.1 源码文件头

- **自己写的文件不加协议头**，协议由根目录 `LICENSE` 统一声明。主仓的后端、管理后台和大屏也是这样做的，只有 BifroMQ 插件模块单独写了版权头。
- 引入的第三方文件，**原有的版权和协议头必须保留**；改过的文件在头部写明改了什么，并登记到 `licenses/README.md`。
- 能写注释的生成物，首行写明由哪个脚本生成。
- `package.json` 写 `"license": "Apache-2.0"`。
- 代码里不写个人邮箱。

### 12.2 可以用哪些协议

| 协议 | 作为依赖 | 复制代码 |
|---|---|---|
| Apache-2.0、MIT、BSD、ISC、BlueOak、Zlib、0BSD、CC0 | 可以 | 可以，保留版权声明并登记 |
| MPL-2.0、EPL、LGPL | 先在 Issue 里讨论 | 不可以 |
| CC-BY-4.0 | 只用于数据和图片，注明作者 | 不可以 |
| GPL、AGPL、SSPL、BUSL、仅限非商业使用、没有写明协议 | 不可以 | 不可以 |

- 双协议的组件选用上面允许的那一种，并在登记时写明。
- AGPL、GPL 的项目（例如 Element、Bitwarden）**只能学习做法，不能复制代码、图标和文案**。
- 网上问答和博客里的代码片段，没有写明协议就按“不可以”处理，自己重新实现。

### 12.3 新增依赖

1. 先看协议，再看这个依赖又带来了哪些依赖。
2. npm：在 `design/` 或 `miniprogram/` 下运行 `node ../scripts/check-licenses.mjs`，CI 也会跑。允许列表写在脚本里，要放宽必须在 PR 里说明理由。
3. Gradle：查看该版本在 Maven 仓库里 POM 文件的 `licenses`，运行 `./gradlew :shared:dependencies` 看它带来的依赖。目前没有自动检查，要人工核对。
4. 直接依赖登记到 `licenses/README.md`，删除依赖时一起删掉。

### 12.4 图标、图片和字体

- 图标优先自己画。引入图标库前要确认协议允许修改和再分发，并登记名称、版本、协议。
- 图片和插画要能说明来源：自己制作、已获授权，或协议允许再分发。截图里不能出现真实用户、设备和服务地址。
- 不打包字体，使用系统字体。确实需要时只用 SIL OFL 1.1 或 Apache-2.0 的字体，并附上协议全文。
- 不使用来源不明的素材，AI 生成的素材要在 PR 里注明。

### 12.5 名称和标志

- 协议不授予 thinglinks 名称和标志的使用权，规则见 `TRADEMARKS.md`。
- `design/brand/` 和 `docs/images/` 里的标志不改颜色、不变形、不和其他图形组合。App 里用 `logo` 变量着色：浅色是标志原来的蓝色，深色背景上换成浅一些的蓝色，否则看不清。
- 微信、支付宝、抖音、Apple 等第三方标志，只按对方的品牌规范用在登录按钮、平台说明这类必要的位置。

### 12.6 发布前

- App 和小程序要有“开源许可”页面，列出打进产物的第三方组件及其版权声明。MIT、BSD、Apache-2.0 都要求这样做。内容由 `node scripts/generate-licenses.mjs` 从 `licenses/README.md` 生成，不手改。
- 核对 `licenses/README.md` 和实际依赖一致。

## 13. 常见操作

**加一个图标**：放入 `design/icons` → 运行脚本 → 三端各看一眼 → 连同生成物一起提交。

**加一个组件**：按第 3 节定层级 → 三端用相同名称和参数 → 过完成标准 → 登记到 `docs/components.md`。

**加一个业务功能**：写进[功能与权限](app-features-and-permissions.md) → 在 `contracts/` 更新接口 → `shared` 写逻辑和测试 → iOS、安卓、小程序各写界面 → 更新 `CHANGELOG.md`。

**加一个设备品类**：先用现有面板组件配置，做不到再新增 L4 组件，不新建页面。新增面板组件要三端一起实现，并把能力版本加 1。
