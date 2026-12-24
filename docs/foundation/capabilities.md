# 系统能力

微信、蓝牙、地图、音视频、语音各有一个统一接口，放在 `PlatformCapabilities` 里。页面不判断平台，换实现只改创建的地方。

| 能力 | iOS | 安卓 | 小程序 |
|---|:-:|:-:|:-:|
| 微信授权 | — | — | 微信小程序可用 |
| 微信分享 | — | — | 只能由用户点分享按钮，内容写在页面的 `onShareAppMessage` |
| 打开地图 | ✓ | ✓ | ✓ |
| 蓝牙、播放和拍摄、录音和识别 | — | — | — |

“—”表示只有接口，还没有接入。

## 怎么用

先看 `available`，为 false 时不显示入口。调用后只有四种结果：`success`、`cancelled`、`unsupported`、`failed`。取消不提示，不支持和失败要提示。

地图的经纬度用 GCJ-02 坐标。设备定位常用 WGS-84，要先转换，否则会偏几百米。

## 怎么接入

实现对应的接口，在创建 `PlatformCapabilities` 的地方换上：iOS 是 `AppModel`，安卓是 `ThingLinksApplication`，小程序是 `src/platform/capabilities.ts`。需要权限的，在实现里用 `PermissionManager` 申请，页面不单独申请。

## 没有接入时

`available` 是 false，调用返回 `unsupported`，不会崩溃。
