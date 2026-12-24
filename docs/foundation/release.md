# 发布

密钥、证书和团队编号都不进仓库。

## iOS

1. 在 `app/iosApp/Config/App.local.xcconfig` 写 `DEVELOPMENT_TEAM = 团队编号`，在 `Prod.local.xcconfig` 写 `TL_BASE_URL`、`TL_TERMS_URL`、`TL_PRIVACY_URL`。两个文件都不会提交；缺网址时构建会停下，说明缺哪个。
2. 在 `app/iosApp` 归档。构建号每次都要比上次大：

   ```bash
   xcodebuild archive -project ThingLinks.xcodeproj -scheme ThingLinks-Prod -destination 'generic/platform=iOS' -archivePath build/ThingLinks.xcarchive -allowProvisioningUpdates CURRENT_PROJECT_VERSION=$(date +%Y%m%d%H%M)
   ```

3. 导出安装包：

   ```bash
   xcodebuild -exportArchive -archivePath build/ThingLinks.xcarchive -exportOptionsPlist Config/ExportOptions.plist -exportPath build/ipa -allowProvisioningUpdates
   ```

4. 用 Transporter 上传 `build/ipa` 里的安装包。
5. 上架后把应用编号写进 `TL_APP_STORE_ID`。要用推送时，在 `App.local.xcconfig` 写 `TL_PUSH_ENABLED = YES`。

**归档验证过，签名、导出和上传还没有做过**，需要苹果开发者账号。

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
