# 版本更新

启动时检查一次，回到前台且距离上次超过 6 小时再查。同意隐私政策之前不查。规则见 `contracts/cases/version-check.json`。

| 情况 | 界面 |
|---|---|
| 低于最低版本 | 整页提示，更新后才能继续使用 |
| 有新版本 | 可以更新、以后再说，或者跳过这个版本 |

## 怎么接入

服务端还没有接口。有了以后实现 `VersionSource`，返回 `VersionPolicy`：

| | 在哪里传入 |
|---|---|
| iOS | `AppModel` 里创建 `UpdateModel` 时的 `source`；上架后把编号填到 `TL_APP_STORE_ID` |
| 安卓 | `ThingLinksApplication.versions` |
| 小程序 | `src/app/version.ts` 的 `source` |

更新地址只接受 https，没有时打开应用商店。小程序由平台下载新版本，重启后生效。

## 没有接入时

不检查，不提醒。查询失败或超过 5 秒也当作不用更新，不影响启动。
