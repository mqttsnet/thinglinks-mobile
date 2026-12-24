# 缓存和分页

## 缓存

断网时还能看到上次的内容。每家企业分开存，退出登录和登录失效时全部清掉。目前还没有业务在用。

- App 在共享逻辑里使用：`cache.read` 先取旧的，`cache.refresh` 取最新的并存起来。
- 小程序用 `useLocalCache()`，方法相同，`read` 多传一个检查格式的函数。
- 格式变了、读写失败都当作没有缓存。
- 没有提供 `CacheStore` 时不缓存，每次都从服务端取。

不要缓存令牌、绑定码和手机号。

## 分页

```kotlin
Pager(pageSize = 20, key = { it.id }) { page -> fetch(page) }
```

- 自动去掉重复的；刷新或搜索后，之前没返回的结果作废。
- 列表里的一项在服务端已经没有、但界面还要留着时，调用 `markGone`，否则下一页会漏。例子见 `spaces.bindablePager`。
- 第一页失败看 `error`，加载更多失败看 `moreError`，已有的内容都会保留。

小程序用 `createPager`，离开页面时调用 `stop`。规则见 `contracts/cases/paging.json`。
