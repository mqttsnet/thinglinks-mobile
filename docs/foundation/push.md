# 推送

目前只有接口，默认构建不带推送授权，不申请通知权限，也不含任何厂商代码。

## 现在已经接好的

- 登录后登记，退出登录时解绑。断网退出时先记下解绑凭证，联网后补上；这份凭证只能用来解绑。
- 点通知和点链接走同一条路，见[扫码、链接和通知](open-targets.md)。
- 推送内容只有编号：`v`、`id`、`tenantId`、`bindingId`、`type`，没有正文和网址。推送标识和绑定号不写日志。
- 通知类型的编号三端一致，不能改：`alarm_urgent`、`alarm`、`todo`、`message`。

## 怎么接入

App 实现三个接口，创建 `ThingLinks` 时用 `PlatformServices(push = PushServices(…))` 传入，缺一个就不启用：

| 接口 | 作用 |
|---|---|
| `PushProvider` | 向系统或厂商申请推送标识，注销，撤掉通知 |
| `PushBackend` | 向平台登记和解绑 |
| `PushStore` | 保存绑定号和解绑凭证 |

- iOS：在 `App.local.xcconfig` 写 `TL_PUSH_ENABLED = YES`，通道启动时设置 `PushTokens.listener`。需要付费的开发者账号。以后要在锁屏显示正文，扩展放在 `NotificationService/`，应用组用 `group.<应用编号>`。
- 安卓：每个通道是一个 `app/android/push/<名称>` 模块，实现 `PushChannel`，用 `ServiceLoader` 登记，并在自己的清单里声明通知权限。在 `local.properties` 写 `thinglinks.push.channels=<名称>`，列出来的才参与编译；一台手机只启用一个，用 `selectPushProvider` 选。
- 安卓给 `selectPushProvider` 传 `languages.localized()`，切换语言后重新建一次通知渠道，渠道名称才会跟着变。
- 小程序：在 `src/platform/push.ts` 实现订阅消息。
- 通知权限用 `PermissionManager` 申请，先说明用途，不要在启动时弹。

## 没有接入时

`push.state` 固定为没有编译，不发请求，不弹窗。小程序的 `subscribe` 返回“不支持”。
