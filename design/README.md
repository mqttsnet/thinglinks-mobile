# 设计源头

颜色、间距、动画、图标和插图只在这里维护一份，由脚本生成 iOS、安卓和小程序的资源。

| 目录 | 内容 | 来源 |
|---|---|---|
| `tokens/` | 颜色、间距、圆角、动画参数 | 主色和 PC 端一致 |
| `icons/` | 图标，24×24，单色 | 本项目绘制 |
| `illustrations/` | 插图，颜色用 `class` 指定，深浅色由脚本各生成一份 | 本项目绘制 |
| `brand/` | 项目标志，使用规则见 [TRADEMARKS.md](../TRADEMARKS.md) | thinglinks 主项目 |

## 重新生成

改完源文件后运行，并把生成物一起提交。CI 会重新生成一遍，有差异就不通过。

```bash
cd design && pnpm install && pnpm build
```

生成物不要手改，下次生成会被覆盖：

| 端 | 位置 |
|---|---|
| iOS | `app/iosApp/DesignSystem/Sources/Generated`、`AccentColor` |
| 安卓 | `app/android/core/designsystem` 里的 `generated`、`drawable`、`drawable-nodpi` 和插图颜色 |
| 小程序 | `miniprogram/src/design/generated`、`miniprogram/src/theme.json` |

图标和插图的画法、各端怎么用，见[工程规范](../docs/CONVENTIONS.md#6-图标与图片)。
