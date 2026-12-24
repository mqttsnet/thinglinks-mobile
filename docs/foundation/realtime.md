# 实时数据

`RealtimeChannel` 负责连接、断线重连和恢复订阅，具体用 WebSocket 还是 MQTT 由 `RealtimeTransport` 决定，目前还没有选定。

## 怎么用

```kotlin
client.realtime.subscribe(topic).collect { content -> }
```

小程序用 `realtime.subscribe(topic, listener)`，返回取消订阅的函数。

- `state` 不是 `connected` 时，页面要继续定时查询。
- 断开后隔 1、2、5、10、30 秒重连，见 `contracts/cases/reconnect-delay.json`。
- 退到后台、退出登录、切换企业时断开。

## 怎么接入

实现 `RealtimeTransport`。App 在创建 `ThingLinks` 时通过 `PlatformServices(realtime = …)` 传入，小程序在 `src/app/client.ts` 传给 `createThingLinks`。

## 没有接入时

`state` 一直是 `unsupported`，不发起连接，页面用定时查询。
