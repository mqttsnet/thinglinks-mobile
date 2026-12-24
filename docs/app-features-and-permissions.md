# 功能与权限

只列第 1 期正在做的。没有列在这里的功能不要开发，先在 Issue 里讨论。

## 功能

| 功能 | 入口权限 | 现状 |
|---|---|---|
| 手机号登录，新号码自动注册；小程序微信登录 | 不需要 | 已完成 |
| 选择、加入、切换企业 | 不需要 | 已完成 |
| 空间：创建、修改、删除、退出、转让 | `mobile:space`、`mobile:space:add`、`mobile:space:edit` | 已完成 |
| 成员：邀请、扫码加入、改角色、移除 | `mobile:space:member` | 已完成 |
| 房间，设备在空间里的名称 | `mobile:space:edit` | 已完成 |
| 绑定、解绑企业设备 | `mobile:space:bind`、`mobile:space:unbind` | 已完成 |
| 首页概览和常用设备 | `mobile:home` | 已完成 |
| 用绑定码添加设备 | `mobile:space:claim` | 接口已定，见 `contracts/planned` |
| 历史曲线、命令记录 | `mobile:device:history`、`mobile:device:command` | 接口已定 |
| 告警列表和处理 | `mobile:alarm`、`mobile:alarm:handle` | 接口已定 |
| 设备面板和控制 | `mobile:device`、`mobile:device:control` | 只有框架 |

登录、选择和切换企业、菜单、语言切换已连接服务端走通：iOS 和安卓在模拟器上，小程序在模拟运行环境里。空间、成员和房间只连接服务端验证过一部分操作。设备页面没有连过真实数据，微信登录没有用真实微信验证；真机、小程序开发者工具、应用商店和正式环境还没有验证。

## 权限

权限分两层，服务端都会再检查一次，App 隐藏入口只是体验。

| | 决定什么 | 不满足时 |
|---|---|---|
| **资源权限** | 能不能用这个功能，由企业管理员在角色里勾选 | 不显示入口 |
| **空间身份**：成员、管理员、所有者 | 能不能在这个空间里做这件事 | 保留入口，点了说明需要什么身份 |

- 选好企业后获取一次资源编码。网关返回 403 时重新获取并刷新界面，不用重新登录。
- 没有菜单权限的标签不显示，只剩一个标签时隐藏标签栏。“我的”始终显示，切换企业和退出登录都在那里。
- 一个资源都没有时，提示“还没有开通 App 功能，请联系企业管理员”。
- 资源编码只维护 [app-resources.json](../contracts/app-resources.json)，规则由 `contracts/cases/space-access.json` 和 `member-access.json` 约束。
