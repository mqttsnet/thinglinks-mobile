# 请求和文件传输

所有请求都走 `ApiClient`，业务代码只写业务方法，页面不直接发请求。规则见 `contracts/cases/api-client.json` 和 `request-retry.json`。

## 统一处理的事

- **请求头和登录态**：令牌过期时自动刷新，同时过期的请求只刷新一次。
- **自动再试**：查询失败后隔 0.3 秒、1 秒各再试一次。写操作不再试，超时的也不再试。
- **取消**：离开页面就停止请求，不提示，也不记日志。刷新令牌和切换企业不会跟着取消。
- **错误**：只有五种，`offline`、`unavailable`、`signed-out`、`forbidden`、`business`。

用查询方式发送、但会产生效果的接口（例如发验证码）要写 `once = true`，否则断网时会重复执行。

小程序的查询要把 `signal` 传给业务方法才能取消。

## 上传和下载

```kotlin
client.files.upload(path, file, name = "a.jpg", contentType = "image/jpeg", progress = { done, total -> })
client.files.download(path, file, progress = { done, total -> })
```

`path` 是接口地址，`file` 是本机文件的完整路径。

- 不限制总时长，30 秒没有进度才算超时。不自动再试。
- App 先写到临时文件，下载完才替换目标文件。小程序返回临时文件路径，要长期保留再调用 `uni.saveFile`。

## 断网恢复

恢复后，正在显示的页面自动重新加载；安卓的表单页只重试没加载出来的内容。

| | 页面怎么用 |
|---|---|
| iOS | `.reloads { }` |
| 安卓 | `ReloadEffect`；进入时只加载一次的页面用 `RecoverEffect` |
| 小程序 | 不用写，查询会自动刷新 |
