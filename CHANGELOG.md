# 更新日志

格式参考 [Keep a Changelog](https://keepachangelog.com/zh-CN/)，版本号遵循[语义化版本](https://semver.org/lang/zh-CN/)。App 和小程序分别发布，标签为 `app-v*` 和 `mp-v*`。

## 未发布

### 新增
- 全新的工程骨架：iOS（SwiftUI）、安卓（Jetpack Compose）、微信 / 支付宝 / 抖音小程序，共用设计变量、图标和测试用例。登录等业务功能还没有实现。
- 简体中文、英文、日文、韩文 README，贡献指南、行为准则、安全策略、支持说明、品牌规则，Issue 和 PR 模板。
- 功能闭环、权限规划、后端配套方案、登录接口清单，都是设计文档。
- 第三方组件及协议清单，以及依赖协议和文档链接的自动检查。

### 变更
- 协议由自定义授权协议改为 Apache License 2.0。
- 最低系统版本改为 iOS 17、安卓 8（API 26）。

### 移除
- 旧的 uni-app 工程，不再维护，需要时可以从 git 历史查看。
