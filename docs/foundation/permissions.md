# 系统权限

相机、相册、定位、麦克风、蓝牙、通知统一用 `PermissionManager` 和 `PermissionGate`。只在用到时申请，不在启动时一次要全部。

| 状态 | 含义 |
|---|---|
| `granted` | 已允许 |
| `limited` | 只允许一部分，例如部分照片、大致位置 |
| `denied` | 还可以再问 |
| `blocked` | 系统不再弹窗，只能去设置打开 |
| `unsupported` | 设备没有这项能力，或者应用没有声明这项权限 |

## 怎么用

页面用 `PermissionGate` 包住需要权限的内容。它负责申请、被拒绝后说明原因、引导去设置，从设置返回后自动重新检查。

## 增加一项

现在只声明了相机。没有用到的权限不要提前声明，应用商店会因此拒审。

- iOS：在 `Info.plist` 补用途说明，键名见 `SystemPermission.usageKey`，再在 `PermissionManager.handlers` 登记怎么查询和申请。
- 安卓：在用到它的业务模块的 `AndroidManifest.xml` 声明，各系统版本要声明哪几个见 `PermissionRequirement.kt`。
- 小程序：见 `src/platform/permission.ts`。

## 没有声明时

返回 `unsupported` 并记一条日志，不会崩溃。
