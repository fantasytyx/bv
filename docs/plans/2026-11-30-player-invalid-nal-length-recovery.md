# 播放器 `Invalid NAL length` 修复

**状态：** 已实施。
**范围：** `player/core`、`app/shared`（ViewModel / Prefs / util）、两端 Activity 的 `VideoPlayerOptions` 构造；不改 Compose UI。

## 问题

点播 `.m4s` 播放中持续缓冲，偶发 `ParserException: Invalid NAL length {contentIsMalformed=true, dataType=1}`（media3 1.11.1 `FragmentedMp4Extractor`）。

## 根因

1. `ProgressiveMediaPeriod.ExtractingLoadable.load()` 用 `getCurrentInputPosition()` 续传，且 `BundledExtractorsAdapter.init()` 在 extractor 已存在时直接返回——**extractor 不重建，续传字节必须精确对齐**。
2. media3 的 `OkHttpDataSource.open()` 只在 200 时用 `bytesToSkip` 跳过，对 206 **不校验 `Content-Range` 起点**。
3. 同一 upos hostname 背后是不同边缘节点/副本，节点忽略 `If-Range` 时会从同一偏移返回另一份字节 → 拼不上 → NAL 长度字段落在样本数据中间。

与编码、清晰度、软硬解、音频渲染器无关；`.m4s` 走 `ProgressiveMediaSource`，不是 HLS/DASH。

## 方案

### 1. 请求层：206 起点校验（根因修复）

- `RangeGuard`：纯函数，返回 `Pass` / `PassUnverified` / `Mismatch`。只校验 `bytes=P-` 与 `bytes=P-E`；后缀 range、多段 range、非 206、以及 200（节点忽略 Range，media3 自己会跳过）一律放行；206 缺/坏 `Content-Range` 放行并告警。
- `MediaResponseGuardInterceptor`：`Mismatch` 时先 `response.close()` 再抛 `IOException`——只有 IO 错误才会让 Loader 重试、让 `CdnFailoverDataSource` 换候选。
- 挂在播放器自己的 OkHttp 客户端上（`newBuilder()` 保留连接池 / Dispatcher / DNS）。
- **不设开关**：校验只拒绝「确定错位」的响应，无法确认时一律放行；回滚走 revert。

### 2. 播放层：两级容器恢复

`ContainerRecoveryPolicy`（纯策略、可单测）：原地重载 → 换 CDN 重载 → 放弃，配额按一次 `playUrl` 计。

- 每一级都 `prepare()` 重建 extractor，再从原位置 `seekTo`。
- `NEXT_CDN` 用 `CdnFailoverState.advanceToNext()`：纯轮换，不把节点标记为不可用。
- 只有一条地址时跳过 `NEXT_CDN`，直接交给上层显示错误。
- 不做「重新取播放地址」这一级：VM 的 `playQuality` 复用已缓存的 `playData`，并不会刷新地址；地址过期由已有的 URL 自动刷新兜底。
- `recoverIfNeeded()`（后台 → 前台）按直播/点播分流，并重置恢复配额。

### 3. 观测

- `onPlayerError` 记录错误码、位置、缓冲位置、在用 CDN、恢复次数。
- `debugInfo` 增加 `cdn: [i/n] host (recoveries=N)`。
- 恢复动作只写 Logcat，不新增跨层回调。

### 4. 直播：无限重连 + 退避

`LiveRetryBackoff`：不设次数上限（断流不可预测，停下就必须手动点），对接口的压力用间隔控制——2s、2s、4s、8s、15s、30s 封顶；退避只在真正发出请求时推进（防抖取消、「已在播放」都不算），确认播起来（`start()` 后 5s 仍在播放）、主动进直播/换画质/换线路/从后台切回时归零。房间已结束（`fetchLiveStreamUrl` 返回 null）仍然直接停。

## 测试

`RangeGuardTest`（8）、`ContainerRecoveryPolicyTest`（5）、`CdnFailoverStateTest`（5）、`LiveRetryBackoffTest`（5）。

```sh
./gradlew :player:core:testDebugUnitTest :app:shared:testDebugUnitTest
```

## 真机验收

- 稿件 `avid 116744576303630`：连续播放、拖动、后台↔前台、换清晰度、下一集、直播、海外代理。
- 日志出现 `range mismatch: requested=P, got=S` 即请求层命中根因。
- 回滚：revert 对应提交。
