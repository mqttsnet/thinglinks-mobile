# 字典和系统参数

名称和颜色来自平台的数据字典，平台上改了，App 不用发版。规则见 `contracts/cases/dict-items.json`。

## 怎么用

- 显示：`DictTag(类型, 值)`。没有取到时显示原值。
- 选择：`DictPicker(类型, 选中的值)`。停用的不能再选，已经选中的仍然显示。
- 小程序的写法是 `<dict-tag type="类型" :value="值" />` 和 `<dict-picker v-model="值" title="标题" type="类型" />`。
- 代码里取：`client.dicts.items("类型")`；一个页面用到几种时用 `load` 一次取。小程序用 `useDict("类型")`。
- 系统参数：`client.parameters.load(keys)`，只能取到标记为“前端可见”的。

## 统一的行为

- 名称按界面语言取字典项的“国际化配置”，没有这种语言时用原来的名称。
- 颜色按 PC 的写法配置，例如 `tag red`、`badge success`，对应到 App 的五种颜色；不认识的用普通颜色。
- 半小时内取过的不再请求。每家企业分开存，断网时用上次的。
