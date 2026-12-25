# 更新日志 / CHANGELOG

> 本文件为发布日志的本地权威来源；每次发布追加一个版本条目，Release 描述由该条目生成。
> 数据来源：docs/requirements/ 需求原文、git log / git diff <上一tag>..HEAD、
> 《修改前后对照表》、全量单测、构建产物核验。

## v0.1.0.2（2026-12-25）

### 更新背景 / 为什么需要这次更新
2021 款理想 ONE 加装耘电车联「理想ONE全互联主机」MK5(RGB)（LIONE）盒子后，在「画面来源 = 自绘车机 UI」下进行 CarPlay 互联时，只看得到互联画面、听不见声音。
两条物理链路（核心）：链路 A（画面 / WiFi 互联通道）：手机自绘车机 UI → 编码（H.264）→ 手机 WiFi 连 CAR-AABB(5GHz) → MK5 盒子（无线 CarPlay 接收）→ LVDS 串联：盒子接在「原车车机 ↔ 中控屏」的 LVDS 传输线之间 → 原车中控屏出画。这条链路只负责画面 + 触摸/控制。链路 B（音频 / 蓝牙 A2DP）：手机播放音乐 / 高德导航播报 → 手机蓝牙 A2DP → 车机蓝牙（原车音响）→ 原车喇叭出声。
关键原因：原车车机不支持盒子接入音频——不是 MK5 盒子没有音频功能，而是原车车机这一侧没有给盒子提供音频输入通道；所以哪怕把音频编码进 CarPlay/AirPlay 媒体流发给盒子，原车也放不出来。音频只能走手机蓝牙 A2DP 这一条路。因此需要在自绘 UI 下把媒体音频从互联通道解耦，交还蓝牙 A2DP。

### 本版变更（相对 v0.1.0.1）
- 新增：自绘车机 UI「设置 → 画面与声音 → 画面来源（自绘界面选中）下方」的「互联通道传输音频」开关（默认开启、仅自绘来源、下次连接生效）；新增 `selfdraw_media_audio_enabled` 配置项（默认 true、旧 JSON 缺字段兼容为 true）。
- 修改：Rust `main_audio_enabled() = enable_audio && selfdraw_media_audio_enabled` 门控（12 处主媒体判断 + `/info` 与 `Modes` 主媒体音频能力声明同步）；`CarUiCaster.kt:842/924` 两处主媒体采集门禁；`SettingsStore.engineConfigJson` 输出 `selfdraw_media_audio_enabled`（非自绘来源强制 true）。
- 修复：无
- **不影响（必须写）**：视频/控制/HID 触摸/地图卡片/Dock/档案/蓝牙配对/通话/铃声/辅助音频、CarWith / Car+ / 系统 CarLife+ 等非自绘来源、WiFi 加入策略、身份改造成果、applicationId/namespace、签名材料、CI 签名闸门、日志前缀语义。
- 音频路由 / 其它行为说明：关闭并重新连接后，不再采集手机系统媒体音频（无 REMOTE_SUBMIX / AudioMix / LOOP_BACK 类 loopback 采集）、不再发起 AirPlay 主媒体建流（无 AUDIO: SETUP、无音频流就绪、无 buffered media）；音乐与导航播报由手机蓝牙 A2DP → 车机蓝牙（原车音响）→ 原车喇叭出声；不新增软件侧音频转发或编码。
- 用户实车查验：合格（用户结论）。
- 提交数 / 变更文件数 / 单测数：1 / 14 / 3358

### 与上一版本对比
- 上一 tag：v0.1.0.1（commit 9e52795e07dce5fa519b98036798606029e1c35a）
- 上一 APK SHA-256：69e96876c047a9b028974b417f83c24012b9300f13091f328b2be6d1cef130ec
- 本版 commit 范围：v0.1.0.1..v0.1.0.2
- Compare：https://github.com/52mod/oneplay-mk5/compare/v0.1.0.1...v0.1.0.2
- 需求档案：docs/requirements/R1_画面与媒体音频分流.md

### 构建与签名
- versionName / versionCode：0.1.0.2 / 2（本批只递增一次）
- APK SHA-256：7352f0f011b6746f74fd610910f449800ca8801e1a85e4f63a7cd939c92fadc2
- 签名证书 SHA-256：7309da14dda1484ef5292436041ea941cb5d5ecb20d6458b4e130f8f373597a8
- 含 lib/arm64-v8a/libhypercar_core.so：是
- 单测：3358 tests / 0 failed

---

## v0.1.0.1（2026-12-25，G3 首次发布，基线条目）

### 更新背景 / 为什么需要这次更新
上游 fw867/hypercar 是通用实现；为形成自己维护的 OnePlay-MK5 分支，需把应用名、作者、仓库、更新来源、
反馈入口、产物名与可见文案统一到 52mod/oneplay-mk5，同时按 GPL-3.0 保留上游版权通告与致谢并新增修改声明。

### 本版变更（相对 fork 初始状态）
- 应用重命名：HyperCar → OnePlay-MK5（106 条资源/可见文案）
- 作者 52mod；About 页改为本仓库地址 + 独立上游致谢行
- README 顶部新增 GPL-3.0 衍生声明；`docs/身份基线.md` 补醒目修改声明及日期
- 更新检查、反馈入口、车机档案链接、CI 产物名与 Release 标题统一到 52mod/oneplay-mk5
- 单测修复：适配重命名后的字符串断言；CtrlHttpHeadTest 改内存流确定性用例
- 构建：NDK 对齐 r27c (27.2.12479018)
- 不影响：applicationId/namespace、签名材料、CI 签名闸门、日志前缀语义

### 与上一版本对比
- 上一版本：无（首次发布）；上游分叉点 7218b99bbb459d2d77b79035311fa9a0e6acdad9（v0.1.0.716）→ 9e52795；
  fa54123 为 G3 前本地基线 HEAD（52mod 身份改造提交），不是上游提交
- Compare：无
- APK SHA-256：69e96876c047a9b028974b417f83c24012b9300f13091f328b2be6d1cef130ec
- 单测：3357 tests / 0 failed
