# 发布

目前只写了小程序。密钥都不进仓库。

## 小程序

```bash
TL_ENV=prod pnpm run upload weixin
```

这样只检查配置并显示要执行的命令，加 `--run` 才构建并上传。平台可以写 `weixin`、`alipay`、`douyin`，环境只能是 `test` 或 `prod`。上传后是体验版，提交审核和发布仍在各平台后台操作。

版本号取自 `miniprogram/package.json`，发布时打标签 `mp-v<版本号>`。

| 平台 | AppID，写在 `env/.env.local` | 密钥放在 `miniprogram/` 下 |
|---|---|---|
| 微信 | `TL_WEIXIN_APPID` | `keys/weixin.key` |
| 支付宝 | `TL_ALIPAY_APPID` | `keys/alipay.json` |
| 抖音 | `TL_DOUYIN_APPID` | `keys/douyin.token` |

- 微信：在后台“开发设置”里下载代码上传密钥，并配置 IP 白名单，不配会上传失败。
- 抖音：令牌只能作为命令参数传，上传时本机的进程列表里看得到，不要在多人共用的电脑上传。
- 支付宝：参数没有找到官方说明，首次使用前先用 `pnpm dlx minidev upload --help` 核对。

用的是各平台官方的命令行工具，运行时临时下载，不随项目分发。**还没有真正上传过。**
