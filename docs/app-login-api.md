# 登录接口清单

> **状态**：2026-12-24 更新。手机号登录、选择和切换企业、刷新令牌、退出已连接服务端走通：iOS 和安卓在模拟器上，小程序在模拟运行环境里。微信登录没有用真实微信验证。以最终代码为准。

## 约定

- 前缀 `/oauth`。请求头 `Authorization` 传客户端凭据。App 用现有客户端；小程序要在“客户端管理”新建类型为“小程序”的客户端。
- **业务结果**按返回体的 `code` 判断，不看 HTTP 状态码，也不比较提示文字。
- **登录状态**由网关用 HTTP 状态码表示：401 是登录失效，403 是没有权限，和业务错误分开处理。
- 登录前的接口（`/anyTenant/**`）不带 `Token`，返回任何错误都不触发刷新令牌，也不当作“登录已失效”，直接按 `code` 提示。其他接口遇到 401 才刷新一次。
- 返回体不是约定的 JSON（例如网关的 502 页面）时，提示“服务暂时不可用，请稍后重试”。刷新令牌时遇到这种情况或 HTTP 5xx，保留登录状态；只有服务端明确拒绝刷新才退出登录。
- 没有企业时 `tenantId` 为空，此时**不要传** `TenantId` 请求头。

## 登录前

| 接口 | 用途 | 要点 |
|---|---|---|
| `GET /anyTenant/loginOptions?platform=` | 可用的登录方式 | `platform`：`WECHAT_MINI`、`WECHAT_APP`、`WECHAT_WEB`。返回里没有自己的 `appId` 就不显示微信按钮 |
| `GET /anyTenant/sendSmsCode?mobile=&templateCode=MOBILE_LOGIN` | 发验证码 | 6 位，60 秒一次 |
| `POST /anyTenant/login` | 登录 | 短信：`{grantType:"MOBILE", mobile, code}`，新号码自动注册。微信：`{grantType:"SOCIAL", platform, appId, authCode}` |
| `POST /anyTenant/social/bind` | 首次微信登录绑定手机号 | 小程序：`{bindTicket, phoneCode}`；App：`{bindTicket, mobile, code}` |

登录返回 `{token, refreshToken, expire, expiration, tenantId}`。如果返回的是 `{bindTicket, bindExpire}`，表示还没有登录，要先绑定手机号，票据 10 分钟内有效。

`tenantId` 为空时进入“选择企业”。

## 登录后（没有企业也能用）

| 接口 | 用途 |
|---|---|
| `GET /anyone/social/list` | 已绑定的第三方账号 |
| `POST /anyone/social/bind` | 绑定，参数 `{platform, appId, authCode}` |
| `DELETE /anyone/social/{id}` | 解绑，同一个微信在其他端的绑定一起解除 |

## 错误码

| 错误码 | 含义 | 客户端处理 |
|---|---|---|
| `-9` | 登录时验证码错误 | 留在本页重新输入 |
| `-12` | 绑定时验证码错误 | 留在本页，票据仍有效 |
| `100200001` | 授权已失效 | 重新授权 |
| `100200002` | 微信服务异常 | 重试，或改用手机号 |
| `100200003` | 平台配置错误 | 提示联系管理员 |
| `100200004` | 没有启用 | 隐藏按钮 |
| `100200005` | 不是大陆手机号 | 改用短信验证 |
| `100200006` | 票据过期 | 重新授权 |
| `100200007` | 关闭了自动注册，且没有账号 | 提示联系管理员 |
| `100200008` | 该微信属于其他用户 | 提示换一个微信 |
| `100200009` | 该用户已绑定其他微信 | 提示用手机号登录后更换 |
