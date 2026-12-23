# 日志、崩溃和埋点

三个统一入口：`Log`、`CrashReporter`、`Analytics`。写入前自动去掉令牌、密码、验证码、绑定码，手机号只留头尾。脱敏在入口做，换成任何实现都绕不过去。规则见 `contracts/cases/log-redaction.json`。

## 怎么用

```kotlin
Log.info("space", "已切换空间")
CrashReporter.record(error)
Analytics.track("bind_device", mapOf("from" to "scan"))
```

- 请求失败由请求层统一记一条，包括方法、路径、错误类型和业务码，不含参数和返回内容。页面不用再记。
- 埋点的事件名和属性名只能用小写字母、数字和下划线，不合规的会丢弃并记日志。
- 小程序对应 `@/core/log` 和 `@/core/monitoring`。

| | 日志写到哪里 | 怎么看 |
|---|---|---|
| iOS | 系统日志 | “控制台”应用，按应用编号筛选 |
| 安卓 | 系统日志 | `adb logcat \| grep thinglinks` |
| 小程序 | 控制台 | 开发者工具 |

## 接入第三方

实现 `CrashSink` 或 `AnalyticsSink`，在[初始化登记处](privacy-and-startup.md)登记为 `afterConsent`，执行时调用 `install`。装上之前的错误和埋点直接丢弃，不缓存。

## 没有接入时

崩溃只写本机日志，埋点直接丢弃，不影响使用。没有捕获的异常记录后仍交给系统，应用正常退出。Swift 的运行时错误（例如数组越界）捕获不到，要靠第三方。
