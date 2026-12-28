# AGENTS.md

> 本文件为 AI 编码 Agent 提供项目速览。详细功能/修改清单见 [README.md](README.md)。

## 项目概述

BV（B 站第三方 Android 客户端），fork 自 [aaa1115910/bv](https://github.com/aaa1115910/bv)，适配 Android Mobile 与 Android TV，使用 **Jetpack Compose**。项目在原 fork 基础上做了大量个人化修改（详情见 README），包括首页标签整合、自定义导航排序、UGC/PGC 详情评论、播放器控制条扩展、合集/分P 跳转、互动视频、画面旋转、弹幕引擎重写等。

## 模块结构

- `app/` - 主应用
  - `app/mobile/` - 移动端入口
  - `app/tv/` - TV 端入口
  - `app/shared/` - 共享业务（共用 ViewModel、Repository、Prefs、`VideoPlayerV3ViewModel`）
- `bili-api/` - HTTP + gRPC API
  - `bili-api/grpc/` - Protobuf 生成代码（含 `proto/` 源文件）
- `bili-subtitle/` - 字幕解析库（含单元测试）
- `player/` - 播放器
  - `player/core/` - 播放器核心（基于 Media3 + ffmpegDecoder 解码器）
  - `player/mobile/` - 移动端播放器实现
  - `player/tv/` - TV 端播放器实现
  - `player/shared/` - 共享播放器逻辑（含**自定义弹幕引擎** `danmaku/`）
- `utils/` - 通用工具
- `symbols/` - 共享 Compose/Symbol 资源
- `macrobenchmark/` - Macrobenchmark 基准测试（冷启动、切 Tab 掉帧；含 `benchmark` 变体）
- `libs/` - **预编译 AAR**（非 Maven 依赖）：`av1Decoder`、`ffmpegDecoder`（详见 [libs/README.md](libs/README.md)）
  - 实际集成进 player/core 的只有 `ffmpegDecoder`；`av1Decoder` 虽在 `settings.gradle.kts` 登记但当前没有任何模块依赖，**不要**默认它会被使用
  - libVLC 仅有 TV 端的可选运行时下载器（`app/tv/.../LibVLCDownloaderDialog.kt`），并未集成到播放器内核；Gradle 9 要求 include 的模块目录必须存在，因此 `:libs:libVLC` 已从 `settings.gradle.kts` 移除
- `buildSrc/` - Gradle build logic（`AppConfiguration.kt`、`ProtobufConfiguration.kt`）
- `docs/` - 项目文档
  - `docs/CONTEXT.md` - 领域术语表（ubiquitous language），新增/改名概念时同步
  - `docs/adr/` - 架构决策记录
  - `docs/plans/`、`docs/specs/` - 功能的设计（spec）与实施计划（plan）
  - `docs/弹幕/` - 弹幕引擎历史资料与性能记录

## 包命名空间约定

所有模块 namespace 以 `AppConfiguration.appId`（`dev.aaa1115910.bv`）为根，按模块添加子包：

| 模块 | namespace |
|---|---|
| `app` | `dev.aaa1115910.bv` |
| `app/mobile` | `dev.aaa1115910.bv.mobile` |
| `app/tv` | `dev.aaa1115910.bv.tv` |
| `app/shared` | `dev.aaa1115910.bv`（与 `app` 同包） |
| `player` | `dev.aaa1115910.bv.player` |
| `player/core` | `dev.aaa1115910.bv.player.core` |
| `player/mobile` | `dev.aaa1115910.bv.player.mobile` |
| `player/tv` | `dev.aaa1115910.bv.player.tv` |
| `player/shared` | `dev.aaa1115910.bv.player.shared` |
| `utils` | `dev.aaa1115910.bv.utils` |

最终 `applicationId` 为 `AppConfiguration.applicationId`（`dev.aaa1115910.bv2`），debug 构建加 `.debug` 后缀，`r8Test` 加 `.r8test` 后缀。

## 构建命令

```sh
# Debug 构建（universal apk，applicationId 会变为 .dev.aaa1115910.bv2.debug）
./gradlew assembleDefaultDebug

# Release 构建（需要根目录 signing.properties）
./gradlew assembleRelease

# Alpha 构建（带 R8 混淆 + 签名）
./gradlew assembleDefaultAlpha

# R8 混淆测试构建
./gradlew assembleDefaultR8Test

# 单元测试
./gradlew testDefaultDebugUnitTest

# 单模块测试
./gradlew :bili-subtitle:test

# Lint
./gradlew lintDefaultDebug
```

## 构建前置

1. **JDK 21**（强制，`AppConfiguration.jdk`）。跑 gradle 前先设好 `JAVA_HOME`，否则报 `Cannot find a Java installation ... matching: {languageVersion=21}`。**`JAVA_HOME` 必须指向 JDK 21 本体，不能指向更新的 JDK**（例如 Android Studio 自带 jbr 现在已是 Java 25）：`bili-api` 没有 `java.toolchain` 块，会用守护进程的 JVM 编译，而 `player/*` 声明了 `toolchain = 21`，两者 bytecode 版本不一致时，任何 `player` 模块的测试只要加载 `bili-api` 的类就报 `UnsupportedClassVersionError`。换过 `JAVA_HOME` 后先 `./gradlew --stop` 让守护进程换 JVM
2. **Android SDK**：`local.properties` 中设置 `sdk.dir`
3. **compileSdk = 37**、**minSdk = 23**、**targetSdk = 36**（见 `AppConfiguration`）
4. **Release/Alpha/R8Test 构建**：根目录需 `signing.properties`（含 `keystore.path`、`keystore.pwd`、`keystore.alias`、`keystore.alias_pwd`）
5. **blacklist.bin**：preBuild 任务从 `blacklistUrl` 自动下载到 `app/shared/src/main/res/raw/`
6. **NDK `27.3.13750724` + CMake `3.22.1`**：`player/core` 的 `src/main/cpp` 用它们编译 signalsmith-stretch 的 JNI 库（见 `AppConfiguration.ndkVersion`、`player/core/build.gradle.kts` 的 `externalNativeBuild`）。`AppConfiguration.ndkVersion` 优先使用 `27.3.13750724`，若本机未完整安装则回退到 Android SDK `ndk/` 下已完整安装的最高版本。**`app` 模块也要声明同一 `ndkVersion`**，否则 AGP 的 `stripDefaultReleaseDebugSymbols` 找不到 strip 工具，release 会把带 DWARF 调试信息的 `.so` 原样打进 APK（曾多出约 3MB）

**单模块快速验证**（只改接口层/播放逻辑时不必打 APK）：

```sh
./gradlew :bili-api:compileKotlin :app:shared:compileDebugKotlin :app:tv:compileDebugKotlin
```

- `bili-api` 是 `kotlin.jvm` 模块，编译任务是 `:bili-api:compileKotlin`（**没有** `compileDebugKotlin` / `assembleDebug` 这类变体任务）
- `app:shared`、`app:tv`、`app:mobile` 是 Android Library，用 `compileDebugKotlin`
- `bili-api` 的单测是**联网集成测试**（如 `BiliHttpApiTest`），需在 `local.properties` 配 `test.sessdata`、`test.uid`、`test.buvid`

## 版本号

在 `buildSrc/.../AppConfiguration.kt` 定义：

- `versionCode` = `git rev-list --count HEAD`（int）
- `versionName` = `major.minor.patch[.hotFix].r{versionCode}.{shortGitHash}`，例：`0.3.0.r1234.abcdef0`
- 修改版本号：改 `AppConfiguration` 的 `major`/`minor`/`patch`/`hotFix`

## 技术栈

- **DI**：Koin 4.2.2（**Compiler Plugin** `io.insert-koin.compiler.plugin`；旧的 `koin-ksp-compiler` 已移除，注解统一用 `org.koin.core.annotation.*`）
- **数据库**：Room（KSP）
- **网络**：Ktor Client + OkHttp
- **序列化**：Kotlinx Serialization
- **播放器**：Media3（已集成 ffmpegDecoder；libVLC/media3Container 库在 `libs/` 但未集成）
- **UI**：Jetpack Compose（Kotlin official 代码风格）
- **K2 Compiler** 已启用（`android.lint.useK2Uast=true`）

## Protobuf

- 源文件在 `bili-api/grpc/proto/`
- `buildSrc/.../ProtobufConfiguration.kt` 的 `usedProtoFiles` 控制**编译时包含**的 proto（未列出自动排除）
- 新增/移除 proto 后需要同步更新 `usedProtoFiles`
- 生成代码随构建自动执行，通常无需手动触发

## 弹幕（Danmaku）

**当前使用自研引擎**（`player/shared/src/main/kotlin/dev/aaa1115910/bv/player/danmaku/`），3 线程架构（Main/ActionThread/CacheThread），Choreographer 帧驱动。

- 历史背景与重构需求：[docs/弹幕/弹幕重构需求.md](docs/弹幕/弹幕重构需求.md)
- 性能优化记录：[docs/弹幕/弹幕库优化.md](docs/弹幕/弹幕库优化.md)
- Code review 报告：[docs/弹幕/弹幕code%20review%20报告.md](docs/弹幕/弹幕code%20review%20报告.md)
- **不要**引用 `akdanmaku` 模块或文件（已从 `settings.gradle.kts` 和各 `build.gradle.kts` 移除，部分注释残留是历史遗迹）
- 集成入口：`app/shared/.../viewmodel/VideoPlayerV3ViewModel.kt`
- 直播弹幕通过 WebSocket 接收（`LiveDataWebSocket`）
- 点播弹幕分片加载（6 分钟/段），15 秒轮询一次
- 当前**不支持发送弹幕**和弹幕评论

## 风控（Geetest / Gaia）

B 站对**未登录 Web 请求**风控最严。改 `bili-api` 的请求形态或极验 UI 前，先看这几条：

- **流程链**：接口返回 `v_voucher`（`code=0` 或 `-352` 且 `data.v_voucher` 非空）→ `POST /x/gaia-vgate/v1/register` 换极验 `gt`/`challenge` → 用户过极验 → `POST /x/gaia-vgate/v1/validate` 换 `grisk_id`（存 `AuthRepository.gaiaVtoken`）→ 带 `gaia_vtoken` / `x-bili-gaia-vtoken` 重试原请求。`v_voucher` 是**一次性**凭证，见 [GeetestChallenge.kt](app/shared/src/main/kotlin/dev/aaa1115910/bv/util/GeetestChallenge.kt)
- **B 站风控已改用极验 v4**，`gt` 是 v4 的 `captchaId`：拿它去请求 v3 的 `gettype.php` 只会返回 `{"status":"error","error":"captcha not found"}`（面板永远加载不出来，`GeetestTvVerifyDialog` 里显示成"验证失败：captcha not found"）。B 站网页侧对 `v_voucher` 走的是 `/x/gaia-vgate/v2/register`（响应 `data.content` 加密）+ `v2/validate`（body 加密），所以 TV 端**不再自己拼 v3 页面**，而是内嵌官方 `risk-captcha-sdk/CaptchaLoader.js`：`CaptchaLoader.load()` → `useCaptcha({riskParams:{v_voucher}})`，Promise 直接 resolve 出 `gaia_vtoken`。走这条路时**不能再调用 v1 register**（会提前消耗 voucher）。验证方式由**屏幕组合的弹窗**决定：ViewModel 只发布 `riskCaptchaVoucher`、收 `onRiskCaptchaVerified(token)`（见 `RiskCaptchaSession`）；TV 组合 `GeetestTvVerifyDialog`，移动端组合 GT3 宿主并用 `requestLegacyGeetest()` 惰性 register。弹窗自己把 Cookie 同步进 WebView（`riskCaptchaCookieCommands`，先清理再写入，避免登出后残留旧 `SESSDATA`）
- **极验 `product: 'bind'` 可能下发点击，也可能下发滑块**。滑块必须发 `DOWN → MOVE → UP`，只发一次点击永远过不了
- **未登录播放**走 `/x/player/wbi/playurl`，并带 `dm_img_list` / `dm_img_str` / `dm_cover_img_str` / `dm_img_inter` 与 `web_location` / `gaia_source` / `isGaiaAvoided`。**不要**给普通游客带 `try_look`——那是"未登录索取受限清晰度"的绕过参数，只在付费视频试看兜底时用；且它只在非 wbi 端点生效
- **PGC 播放地址**走 `/ogv/player/playview`（`bili-api` 的 `getOgvVideoPlayUrl`），固定 `biz_type=ogv` / `scene=normal` / `version_name=4.10.2` / `app_id=100`；`season_id` 可选（只给 `ep_id` 也能解析，响应会回带），需 wbi 签名（已加进 `encApiSign` 的 `isWbiRequest`），且**缺 `buvid3` cookie 会直接返回 `-400`**
- **指纹要自洽**：`buvid3` 与 `buvid4` 必须来自同一次 `/x/frontend/finger/spi`（`WebCookieManager` 会把服务端签发的 buvid3 回写到 `Prefs.buvid3`）。web 接口要带 `buvid3`，详情接口另加 `Referer: https://www.bilibili.com/`，不要用 `skipAddBuvid3Cookie()` 把指纹清掉
- **风控是累计行为**：单次请求探针（换 cookie 组合、换 UA）通常都返回 `code=0`，不能据此判断"不会触发"；也不要只看 1~2 个文件就下结论，下结论前先把关键词在两个仓库里搜全

参照实现：同源 fork `leonwu85-bv`（工作区另一个根目录）在这条链路上更完整，可对照其 `BiliHttpApi.getVideoWbiPlayUrl` 与 `GeetestTvVerifyDialog`。

## CI / Git 工作流

- `develop` → Alpha Build
- `feature/*` → Feature Build
- `release` tag → Release Build

## 开发注意事项

- **改动前先判定目标端**：TV 入口在 `app/tv`，Mobile 入口在 `app/mobile`，两端的 UI/交互是各自实现的。用户说"TV 版"时默认只改 `app/tv` 与共享层，不要顺手动 `app/mobile`；另一端的对应实现只在明确要求时改
- **TV 遥控：长按 ≠ 单击**，不要用时间阈值区分（"弹窗后 400ms 内忽略点击"这类改法会被否掉——超过阈值再松手仍会误触发，且手感变差）。按按键序列判断：长按的 `isLongPress` KeyDown repeat 与随后那次 KeyUp 必须成对处理，"跳过下一个 KeyUp"的标记要在**同一个键**的 KeyUp 上无条件清除，不能只在某个条件分支里清——残留标记会吞掉下一次真实按键，此处已回归过一次。涉及 `VideoPlayerV3Screen.kt`（`skipNextKeyUpCancel`）、`VideoPlayerController.kt`、长按卡片弹出的操作菜单时，先枚举「长按中 / 松手 / 无倒计时」三种组合
- 极验/风控 UI 有**三处**实现，别只找到一处就下结论：`app/mobile` 的 `LoginScreen`、移动端播放页（内联官方 Sensebot SDK，仍是 v3，遇到 v4 题目会失败）、`app/tv` 的 `GeetestTvVerifyDialog`（自绘 WebView，内嵌 B 站官方风控 SDK）+ `SmsLoginContent`
- Kotlin 代码风格 `official`（已在 `gradle.properties` 配置）
- `nonTransitiveRClass=true` 已启用
- Compose Compiler Reports 输出到 `build/compose_build_reports`
- ProGuard 规则集中在各模块 `proguard-rules.pro` / `consumer-rules.pro`
- **音量均衡是「服务端响度元数据驱动的静态增益」**（`player/core/src/main/kotlin/dev/aaa1115910/bv/player/audio/`）。增益只由 `AudioBalanceGain.gainDb()` 一处决定（纯函数、有单测），公式固定为「档位目标 − `measured_i`」；**不要改去读服务端的 `target_offset`**——它是单值、不随档位变化，读它会让标准/影音算出同一增益、三挡失效（`AudioLoudness` 已刻意不带该字段，`VolumeInfo` 仍留档）。处理器只做「乘增益 + 50ms 线性斜坡」——没有响度测量、没有统计窗口、没有限幅器，所以不会抽吸也不改音色。**没有元数据就整体旁路**：gRPC UGC 会映射 `playershared.VodInfo.volume`（只是没有 `multi_scene_args`，两挡会退化成同一个目标），而 gRPC PGC 的 proto 里根本没有 `volume` 字段，所以走 App(gRPC) 接口的 PGC 稿件拿不到元数据、均衡不生效。挡位三挡「关闭 / 标准模式（`normal_target_i`）/ 影音模式（`high_dynamic_target_i`）」，挡位自身不带目标响度。元数据来自 `playurl` 的 `video_info.volume`（`bili-api` 的 `VolumeInfo` → `player/shared` 的 `AudioLoudness`），由 `VideoPlayerV3ViewModel` 在换集与播放器重建时推送（漏推会让下一集沿用上一集的增益）。**验收标准仍是真机试听**，汇报时把「单测结论 / 真机结论」分开写；单测只覆盖增益判定与处理器算术
- **播放器的时间伸缩引擎可选 Sonic / signalsmith-stretch**（`player/core/src/main/cpp/`，JNI 库 `libsignalsmith_stretch.so`）：`BvAudioProcessorChain` 把「音量均衡 → 跳过静音 → 时间伸缩」串起来，引擎通过 `Prefs.playerTimeStretchEngine` → `VideoPlayerOptions.timeStretchEngine` 选择，默认 `Sonic`（media3 自带，CPU 占用低），可选 `Signalsmith`（`SignalsmithStretchAudioProcessor`，signalsmith-stretch `presetDefault`，音质更好但 CPU 占用约为 Sonic 的数倍）与 `SignalsmithCheaper`（同引擎的 `presetCheaper`：分析窗更短且默认 `splitComputation=true`，CPU 占用更低、音质略逊）；`TimeStretchEngine` 按 ordinal 持久化，新增档位只能追加在末尾。CMake 参数用 `-DANDROID_STL=c++_static`（静态链接 libc++）并加 `-fvisibility=hidden -fvisibility-inlines-hidden` 与 `-Wl,--gc-sections -Wl,--exclude-libs,ALL -Wl,--icf=all`：项目里只有这一个 C++ 原生库，静态链接只带入它用到的 STL 部分，`libc++_shared.so`（4 ABI 约 6.3MB）不会进 APK；不要把 STL 改回 `c++_shared`，也不要去掉 `app` 模块的 `ndkVersion`（否则 APK 会多出约 9MB）。JNI 的输入 / 输出都走 direct `ByteBuffer`（C++ 用 `GetDirectBufferAddress` 直接读写，稳态不再有 Java 堆字节数组的额外拷贝；非 direct 输入会拷进复用的 direct 缓冲兜底，seek 的预卷也攒在 direct 缓冲里）。处理器用「流开头 `seek` 前 `inputLatency()` 帧 + 丢掉 `outputLatency()` 帧预卷」对齐时间轴，`onQueueEndOfStream` 必须**幂等**（`AudioProcessingPipeline` 在上游处理器已 ended 时会在每轮 `processData` 反复调用下游的 `queueEndOfStream()`；不幂等会无限重复吐尾部，每次改倍速的排空阶段卡死，表现是无声且改回 1x 也无法恢复）。改这块除了要保住「补 `inputLatency()` 帧零输入再 flush」的计数关系，还要保住只生效一次的语义。`applyPlaybackParameters` 同时把 `speed` 与 `pitch`（`setTransposeFactor`）转给处理器；`buildAudioSink` 固定 `setEnableFloatOutput(false)`——DefaultAudioSink 的 float 输出分支不挂 audioProcessorChain，打开会让整条链静默失效。支持多声道 PCM（`kMaxChannels=32`，7.1.4 的 12 声道 / 9.1.6 的 16 声道）；杜比音效/全景声走 bitstream 直通时 media3 会绕过整条 AudioProcessor 链（变速、音量均衡、跳过静音都不生效，属 media3 的 by design），只有解码成 PCM 时才走这条链
- 偏好设置统一在 [app/shared/.../util/Prefs.kt](app/shared/src/main/kotlin/dev/aaa1115910/bv/util/Prefs.kt)

## 常见坑

- 修改 `AppConfiguration` 的版本号常量会立即影响所有变体，无需同步其他文件
- 升级 AndroidX 前先确认 minSdk 上限（以下 minSdk 已用 AAR manifest 逐个核过）：**Compose 1.12.x 仍是 minSdk 23**（1.13 起才是 24）；**Material3 最后支持 minSdk 23 的是 `1.5.0-alpha25`**（alpha26+ 为 24）；Navigation 2.10+、WebKit 1.16+ 需 24；tv-material 最新就是 1.1.0、tv-foundation 最新是 1.0.0（无需再找新版）。Compose 1.13+ 还需要预览版 `android-37.1`（本机只有 `android-37.0`）
- 调整 protobuf 后必须确认 `ProtobufConfiguration.usedProtoFiles` 同步更新，否则会被静默排除
- Koin：新增 `@Module` 类要一并加 `@Configuration`，否则 `@KoinApplication`（`BVKoinApp`）不会跨 Gradle 模块发现它；`@KoinViewModel` 的包是 `org.koin.core.annotation`
- 弹幕引擎改动需同时关注 `player/mobile` 和 `player/tv` 两端的 `BvPlayer.kt`（分别集成 `DanmakuView` 和 `DanmakuLayer`）
- 依赖的 AAR 在 `libs/`，不是从 Maven 拉取的；版本变动需重新打包并替换
- **Coil `rememberAsyncImagePainter` 必须在请求里显式给尺寸**（如 `.size(Size.ORIGINAL)`），否则请求尺寸取「画布尺寸」——也就是上一张图绘制时的尺寸，且该尺寸会进内存缓存 key（Coil 2.7.0 `AsyncImagePainter.updateRequest()` 的 `size { drawSize…first() }` + `Precision.INEXACT`）。同一个 painter 槽位切换多张图时（如 `FullscreenImageViewer`）会继承前一张的尺寸、越切越小；同一 URL 还会命中该尺寸的缓存。注意：`AsyncImage` 自带 `ConstraintsSizeResolver`，不吃这个坑；固定尺寸宫格缩略图（`app/mobile` 的 `DynamicItem`/`CommentItem`）反而应保留画布尺寸解码，改成 `Size.ORIGINAL` 会把大图解码成缩略图，属内存回退。图片查看器的新实现照 [FullscreenImageViewer.kt](app/tv/src/main/kotlin/dev/aaa1115910/bv/tv/component/FullscreenImageViewer.kt) / 移动端 `ImagePreviewer` 的写法
- PGC 新端点 `/ogv/player/playview` 的响应是**纯 snake_case**（旧 PGC v2 是 snake + camel 双份），且 `video_info.type` 有两种结构：`2` = DASH（有 `dash`，无 `durl`）、`3` = 非 DASH（无 `dash`，只有 `durl`/`durls` 的 MP4，试看场景）。改相关模型时注意：`durl[*]` 不带 `ahead`/`vhead`，`dash.audio[*]` 不带 `width`/`height`/`frame_rate`/`sar`/`start_with_sap`/`codecid`，`support_formats[*]` 常缺 `superscript`（`bili-api` 的 `OgvPlayViewDataTest` 守着这些放宽）；跳过片头/片尾在 `data.video_extra.clip_info`（`clip_type` 为数字，1=OP 2=ED 3=HE 4=MULTI_VIEW 5=AD），**不是** `video_info.clip_info_list`
