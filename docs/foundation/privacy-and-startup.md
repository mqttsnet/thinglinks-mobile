# 隐私同意和初始化

用户同意隐私政策之前，不能初始化第三方组件，也不能读取设备信息。所有启动时要做的事都在 `StartupRegistry` 登记，不能在别处初始化。

| 阶段 | 什么时候执行 | 放什么 |
|---|---|---|
| `always` | 启动就执行 | 不涉及个人信息的，例如本机日志 |
| `afterConsent` | 同意之后，按登记的顺序 | 崩溃收集、埋点、推送等第三方组件 |

## 怎么用

登记的地方：iOS `App/Startup.swift`、安卓 `ThingLinksApplication`、小程序 `src/app/startup.ts`。

```kotlin
startup.register("crash", StartupPhase.AFTER_CONSENT) { CrashReporter.install(VendorCrashSink()) }
```

- 每项只执行一次。用户中途同意的，同意后立即执行，不用重启。
- 某一项失败只记日志，不影响启动和其他项。
- 页面不用判断有没有同意，根页面已经拦住。

规则见 `contracts/cases/startup.json`。

## 协议有新版本时

把协议版本加一，用户下次打开时要重新同意。同意记录只存在本机，退出登录不清除。

## 没有配置时

没有配置协议地址时，点击提示“协议尚未配置”；生产环境不能构建。

## 小程序

微信不允许一打开就强制登录或授权，所以没有同意时可以先浏览首页，点“登录”才要求同意。
