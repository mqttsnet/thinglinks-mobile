# 共用契约

`app-resources.json` 是 App 菜单和按钮的唯一清单，App 和小程序的常量由 `scripts/generate-resources.mjs` 生成，服务端也按它登记资源和接口。说明见[功能与权限](../docs/app-features-and-permissions.md)。

`cases/` 存放测试用例，KMP 和小程序跑同一份，保证两边行为一致。改规则时先改用例，再改两边实现。

| 文件 | 约束什么 |
|---|---|
| `api-client.json` | 请求头、错误分类、令牌刷新。`replies` 是服务端依次返回的内容，其中 `body` 写成字符串表示返回的不是 JSON；`sent` 是应当实际发出的请求，没有写 `token`、`tenantId` 表示不能带这个请求头，没有写 `sessionAfter` 表示已退出登录或一直没有登录 |
| `auth-errors.json` | 登录接口特有的错误码怎么处理 |
| `connect-status.json` | 设备连接状态的取值，未知取值要能兜底 |
| `date-times.json` | 服务端的时间在中英文界面上怎么写 |
| `dict-items.json` | 平台字典的一项怎么显示：按语言取名称、颜色、停用后还能不能选 |
| `endpoints.json` | 每个业务方法发出的请求和解析结果 |
| `invitation-codes.json` | 从二维码内容里识别空间邀请 |
| `languages.json` | 用户没有选过语言时，按系统语言用中文还是英文 |
| `log-redaction.json` | 日志里的令牌、密码、验证码、绑定码和手机号怎么去掉 |
| `member-access.json` | 能不能对某个成员任命管理员或移除 |
| `menus.json` | 平台配置的菜单怎么变成标签栏和“我的”里的入口 |
| `open-targets.json` | 从二维码和链接里识别要打开的目标：空间邀请、设备绑定码、通知 |
| `paging.json` | 分页怎么去重、列表变化时怎么不漏。`gone` 是服务端少了一项，`insert` 是最前面多了一项，`requested` 是实际请求的页码 |
| `panel-layout.json` | 面板组件怎么排成行，不认识的组件换成什么 |
| `panel-parse.json` | 面板描述怎么解析，写错时怎么处理 |
| `panel-types.json` | 没有指定组件时，每种属性用哪个 |
| `pending-target.json` | 打开目标之前依次等登录、平台确认、切换企业、权限加载 |
| `property-values.json` | 设备上报的文字能不能显示，数值属性只接受数字 |
| `reconnect-delay.json` | 实时通道断开后多久重连 |
| `request-retry.json` | 哪些请求失败后自动再试 |
| `space-access.json` | 资源权限和空间角色合在一起后，每个操作是可用、隐藏还是提示 |
| `space-errors.json` | 空间接口特有的错误码怎么处理 |
| `startup.json` | 同意隐私政策前后，启动时要做的事哪些执行、按什么顺序。`failing` 是执行时会出错的，`ran` 是实际执行过的 |
| `switch-values.json` | 两个取值里哪个是开、哪个是关，看不出来时不用开关 |
| `tenant-entry.json` | 扫到其他企业的邀请时，要切换、加入还是不能进入 |
| `thing-model.json` | 没有配置面板时，按物模型自动选择控件 |
| `version-check.json` | 要不要提醒更新、是不是必须更新 |

`planned/` 是已经和服务端定下来、两端还没有实现的接口，格式和 `cases/` 相同，不参与测试。实现时把用例移进 `cases/`，两端开始跑。补充说明：

- 历史曲线返回的 `startTime` 可能比请求的晚，只包含设备进入空间之后的数据，界面要说明。
- 启动配置查询失败时会报错，不会返回空数组；这时继续用上次的权限，不能当成没有开通。
- 手动输入的绑定码忽略大小写、空格和连字符，由服务端处理，两端原样提交。
- 扫到其他企业的绑定码时，和空间邀请一样，先按 `tenant-entry.json` 加入或切换企业。

服务端接口定义快照以后也放在这里，用来发现接口变化。
