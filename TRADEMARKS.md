# Brand usage / 品牌使用规则

The Apache License 2.0 grants no permission to use the thinglinks or MqttsNet names or logos (Section 6). You may use your own product name, app identifier, logo and visual identity. You may accurately identify the origin of the software, for example “built on thinglinks”. Use of either name or logo to claim official certification, partnership or endorsement requires permission from the relevant rights holder. For the thinglinks name and logo, these rules match those of [thinglinks](https://github.com/mqttsnet/thinglinks) 1.5.0.

Apache License 2.0 第 6 条不授予 thinglinks 和 MqttsNet 这两个名称及其标志的使用权。你可以更换自有产品名称、应用标识、标志和界面风格，也可如实说明“基于 thinglinks 开发”。宣称官方认证、官方发行或合作伙伴身份须取得相应许可。其中 thinglinks 名称和标志的规则与 [thinglinks](https://github.com/mqttsnet/thinglinks) 1.5.0 一致，不更改代码许可证的授权范围。

## Before you publish your own build / 发布自己的版本之前

Replace the following before you submit a modified app or mini program to a store or make it available to the public.

把修改版提交到应用商店、小程序平台或公开提供下载之前，请先替换以下内容。

| Item / 内容 | Location / 位置 |
| --- | --- |
| App name / 应用名称 | iOS: `app/iosApp/Config/{Dev,Test,Prod}.xcconfig`<br>Android: `app/androidApp/src/{main,dev,qa}/res/values/strings.xml`<br>Mini programs / 小程序: `miniprogram/manifest.config.ts` |
| App icon / 应用图标 | iOS: `app/iosApp/Resources/Assets.xcassets/AppIcon.appiconset/`<br>Android: `app/androidApp/src/main/res/drawable-nodpi/` |
| App identifier / 应用标识 | iOS: `app/iosApp/Config/App.xcconfig`<br>Android: `app/androidApp/build.gradle.kts` |
| Logo / 标志 | `design/brand/`, `docs/images/` |

Keep [LICENSE](LICENSE), [NOTICE](NOTICE) and the third-party notices when you distribute your build. 分发时仍须附上 LICENSE、NOTICE 和第三方声明。

## Example wording / 使用示例

- **Compatibility / 兼容性** — “Acme Gateway works with thinglinks” describes a tested integration. 已验证兼容的产品可以标注“示例网关，兼容 thinglinks”。
- **Distributing a fork / 分发修改版** — “Acme Home, based on thinglinks. Operated by Acme.” 可以写“示例智家，基于 thinglinks，由示例公司运营”，让用户能识别实际提供方。
- **Official status / 官方身份** — Use wording such as “official thinglinks app” or “thinglinks certified partner” only with authorization. “thinglinks 官方 App”“thinglinks 官方认证合作伙伴”等称谓须取得授权。

Third-party names and logos, such as WeChat, Alipay, Douyin, Apple and Android, belong to their respective owners. 微信、支付宝、抖音、Apple、Android 等第三方名称和标志归各自权利人所有。

For brand permission requests, email [mqttsnet@163.com](mailto:mqttsnet@163.com) with the proposed wording or artwork and where it will appear. 品牌授权可通过该邮箱联系，附上拟使用的名称、文案或图样，以及使用场景。

[License / 许可证](LICENSE) · [Support / 联系方式](SUPPORT.md)
