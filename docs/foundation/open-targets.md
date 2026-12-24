# 扫码、链接和通知

三种入口都变成一个“要打开的目标”，走同一套流程：等登录 → 需要时由平台确认 → 切换或加入企业 → 等权限加载 → 打开。规则见 `contracts/cases/open-targets.json` 和 `pending-target.json`。

## 怎么用

页面只负责交出去，不自己判断企业和登录：

```kotlin
OpenTarget.parse(text)?.let(client.pending::offer)
```

小程序用 `usePendingTarget().offer(target)`，链接从启动参数 `link` 取。

表单页要登记有没有改过（iOS `.unsaved()`，安卓 `TrackUnsaved`），切换企业前会先问用户要不要离开。

只有一处代码负责打开：iOS 的 `OpenCoordinator`、安卓的 `TargetOpener`、小程序的 `app/open-coordinator.ts`。

## 安全规则

- 链接是 `thinglinks://`，任何应用都能发来，所以只取编号，不接受网址和要执行的动作。
- 通知先由平台确认是本人的，再切换企业。不会替用户加入企业。
- 开发、测试、生产包都注册了这个链接，同时安装时由系统或用户选择打开哪一个。
- 目标只放在内存里，不写日志。登录失效时只保留通知，其他的清掉。

## 增加一种

1. 在 `contracts/cases/open-targets.json` 加用例。
2. 在共享逻辑的 `OpenTarget` 和小程序的 `open-target.ts` 登记怎么识别。
3. 在三端负责打开的那一处写怎么打开。

## 没有接入时

没有提供 `NotificationConfirmer` 时，点通知提示“消息功能即将支持”，不切换企业。设备绑定码提示“即将支持添加设备”。
