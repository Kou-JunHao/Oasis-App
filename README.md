# Oasis

> 面向 Android 的第三方客户端 · Kotlin + Jetpack Compose 原生实现

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Version](https://img.shields.io/badge/version-3.0.0-blue)](https://github.com/Kou-JunHao/Oasis-App/releases)
[![License: AESL 1.0 (No Claude)](https://img.shields.io/badge/license-AESL%201.0%20%28No%20Claude%29-crimson)](LICENSE)

Oasis 是一个面向「慧生活798」账号的无广告控制客户端，包名 `uno.skkk.oasis`。当前 `main` 分支为 Kotlin + Jetpack Compose 原生重写版本，提供设备管理、钱包与积分任务、订单与支付、多风格界面、应用内更新与桌面小部件等能力。

> 本项目为非官方客户端，与「慧生活798」官方无任何关联，仅供学习与研究使用。

---

## 目录

- [功能特性](#功能特性)
- [界面与设计系统](#界面与设计系统)
- [架构与目录结构](#架构与目录结构)
- [技术栈](#技术栈)
- [环境要求与构建](#环境要求与构建)
- [核心实现](#核心实现)
- [测试](#测试)
- [版本规范与发布](#版本规范与发布)
- [分支策略](#分支策略)
- [已知限制](#已知限制)
- [贡献者与致谢](#贡献者与致谢)
- [许可与免责声明](#许可与免责声明)

---

## 功能特性

### 账号与登录

- 图形验证码 + 短信验证码登录；验证码按 `120×40` 实际比例完整等比显示。
- 登录与积分提交使用 keyed BLAKE3 签名，基于服务器 `Date` 响应头校正时钟。
- 登录态保存在本地 `oasis_prefs`，兼容本地凭据注入调试。
- 任意接口返回 `code=-99` 或 HTTP `401` 时，统一经 `OasisAuthBus` 清理登录态并回到登录页，同时给出页面提示与浮层 Toast。
- 登录页右上角可直接进入「更新与镜像」设置，无需登录即可检查更新。
- 账号页支持修改昵称、设置/修改交易密码、短信重置交易密码（7 天 3 次）、积分抵扣开关、重新读取账号信息。

### 支付与收款设置

- **免密支付签约**：查询官方签约渠道，通过支付宝 SDK `OpenAuthTask(BizType.Deduct)` 完成支付宝免密签约与解约。
- **收款信息**：展示当前收款方式、状态与脱敏账号；支付宝账户支持通过图形验证码 + 短信验证码修改姓名/账号。
- **支付渠道**：对齐官方 `bill/pay/channels`，充值下单与订单支付前先确认支付宝渠道可用。

### 设备管理

- 状态 Hero 卡片与分组列表；分组、备注、置顶顺序持久化于本地 SQLite。
- 分组 + 搜索（备注/名称/ID/地址）组合筛选，置顶记录按最近置顶优先且不绕过分组与搜索。
- 仅在线设备可启动/停止：乐观更新 + API 失败回滚 + 最多 6 次确认轮询（700ms 间隔）；操作期间互斥，防止重复点击。
- 15 秒前台轮询，设备详情页 5 秒轮询（累计出水量、实时流速、脉冲、工作模式、错误码、付费方式、分路）。
- 支持手输设备 ID 添加、CameraX + ML Kit 扫码添加、二次确认移除、设为桌面小部件/快捷磁贴默认设备。

### 钱包、积分与任务

- 钱包概览、水卡总览、水卡列表/明细、充值、积分明细、积分兑换、用水估算。
- 每日签到独立二级页：7 天签到日历、连签奖励、水卡/快捷签到。
- 任务中心独立二级页：与官方任务接口同步，按 `apply` 区分特别任务/每日任务。
  - `popsreen`：直接调用官方积分接口一键领取 +10（每日 3 次，无需观看广告）。
  - `yuyuetui_2/3`：应用内 H5 页面，通过 `harmonyAndroidScore` JS 桥完成后刷新。
  - `1705776998`：服务端仅认 SSV 广告回调，当前版本不可直领。
  - `mm_yuanwei`：需在官方 App 完成。
  - 任务提交与签到共享 30 秒提交冷却。

### 订单与支付

- `bill/lst-owner` 服务端 `status` 筛选与分页：全部、未付款、待确认、已付款、付款失败、核算中、已取消。
- **统一排序**：所有订单按创建时间 `ctime` 倒序展示（最新在前）；`ctime` 缺失时回退 `utime`。不按状态或更新时间重排，避免旧取消单/状态变更单被顶到最前；筛选、刷新、加载更多后均重新排序。
- 订单行展示类别图标、更新时间、官方支付方式名称、金额、状态及退款方向（`dir=2` 显示“已退款/退款中”）。
- 详情页 `bill/view-full`：商品明细、优惠、实付、订单类型、支付方式、商户、设备、备注、创建/更新时间。
- 未付款正向订单支持官方渠道查询与支付宝支付（`trans/prepay/21`）；待确认/付款失败订单支持“确认支付状态”。
- 取消订单走 `bill/cancel`，仅正向未付款/待确认状态允许取消。

### 外观、设置与支持

- 设置页顶部为账号卡片（真实官方头像 + 昵称 + 手机号 + UID），下方为外观、更新与客户端、支持与关于分组。
- 独立的二级入口：
  - **支持**：帮助与在线客服、隐私协议、用户协议。
  - **关于**：Oasis App、版本号、14 位构建号、构建时间、框架、作者、UI 库，以及开源许可、免责声明。
  - **支持作者**：支付宝收款码、微信收款码、Buy Me a Coffee 三种支持方式，以及可交互贡献者头像墙。
- 隐私协议、用户协议、帮助 FAQ、在线客服均通过应用内 WebView 打开，逐级返回不跳外部浏览器。
- 支持作者贡献者墙移植自 DuckDetector：六边形头像排列，支持拖动、双指缩放、惯性回弹、边缘渐隐，点击头像查看简介、角色标签与 GitHub 链接。

### 更新与分发

- GitHub Release 检查（语义版本比较、按 ABI 选择 APK），支持官方源、gh-proxy、自定义镜像与失败回退。
- OkHttp 下载到应用私有 `cacheDir/updates`，显示下载进度，不写公共下载目录。
- 安装前检查未知来源权限；使用 `PackageInstaller` 会话安装，APK 复制入会话提交后立即删除本地缓存。
- 通过显式 `PendingIntent` 接收安装结果：成功、取消、被阻止、冲突、不兼容、无效包、存储不足；应用存活时 Toast 提示，自更新进程被杀时下次启动核对版本并提示结果、清理残留缓存。
- 启动时自动检查更新（可关闭），更新检查失败自动按镜像列表回退。

### 桌面能力与本地存储

- 桌面小部件、快捷设置磁贴、接水监测前台服务（10 秒用量轮询 / 30 秒积分流水结算）及通知。
- **SQLite（`oasis.db` v1）**：`device_groups`、`device_group_map`、`device_notes`、`pinned_devices`、`meta` 五张表；首次启动自动从旧 SharedPreferences JSON 迁移，写入 `device_local_migrated=1`。
- 登录 token、外观主题、桌面小部件参数保留在 SharedPreferences，兼容现有小部件与凭据注入。

### 客户端协议伪装

- 请求头统一 `ApplicationType: 1,1`、`VersionCode`、`User-Agent: Android_ilife798_<version>`。
- 伪装版本号来源优先级：用户自定义 > 原厂小米商店动态获取（3.1.11）> 本地缓存 > 内置基线；失败进入 10 分钟冷却；支持在设置页查看来源与手动刷新。

---

## 界面与设计系统

### 四套原生 UI 库

四套风格均由各自原生组件库渲染，不使用自绘仿制主题：

| 风格 | 原生库 | 特性 |
|---|---|---|
| **Material** | Material 3 Expressive + `materialkolor` | 可收起大标题顶栏、`ShortNavigationBar`、分段列表卡片、9 种调色方案、Material 2021/2025 ColorSpec、动态取色 |
| **MIUIX** | `top.yukonga.miuix.kmp`（经 `uihelper`） | OS4 实时玻璃顶栏与悬浮胶囊底栏，可切 OS3 |
| **Fluent** | `io.github.compose-fluent:fluent-android` | WinUI 3 / Fluent 2，亚克力顶栏、冷雾 Mica |
| **Glasmio** | `io.github.neoruaa.glasmio` | 液态玻璃材质、原生分组背景、折叠大标题、玻璃底栏 |

自适应外壳、主题令牌与设置组件来自 DuckDetector 的 `uihelper`（Apache-2.0，已 vendored 到 `uihelper/`）。MIUIX 视觉与交互参考 [KernelSU](https://github.com/tiann/KernelSU)。

### 页面规范

- 二级页统一通过 uihelper `DetailPageHost` 承载：Material 使用大标题顶栏，MIUIX 使用原生顶栏，Fluent 使用亚克力顶栏与居中返回键，Glasmio 使用原生 `GlasmioPageScaffold` / `PageTopBar` 恢复玻璃背景。
- 所有二级页支持顶部返回按钮与系统返回键，返回保持上一级页面。
- 页面只保留标题、状态、短副标题与操作按钮，不显示接口名、实现细节与大段解释。
- 单行列表项不预留第二行高度；空白描述统一按无副标题处理。
- 瞬时提示统一走全局浮层 `OasisToastHost`（Popup 胶囊、自动消失、不挤动布局）。
- WebView 页面在 Miuix/Fluent 下关闭材质/模糊叠层，避免独立 Surface 被裁剪。
- 预测性返回：Manifest 启用 `enableOnBackInvokedCallback`；Android 14+ 可在「外观与主题 → 导航与手势」通过 `HiddenApiBypass` 动态开关。

---

## 架构与目录结构

```text
Oasis/
├── app/
│   ├── src/main/java/uno/skkk/oasis/
│   │   ├── MainActivity.kt / OasisApplication.kt
│   │   ├── data/          # 网络、签名、会话、SQLite、更新、镜像、策略
│   │   ├── ui/            # OasisApp 导航骨架、ViewModel、UiState
│   │   ├── ui/screens/    # 业务页面与可复用 Compose 组件
│   │   ├── ui/theme/      # 四风格主题、令牌、字体、形状
│   │   └── widget/        # 小部件、快捷磁贴、前台监测服务
│   ├── src/main/res/      # 图标、收款码图片、小部件资源
│   ├── src/test/          # JVM 单元测试
│   └── build.gradle.kts
├── uihelper/              # 可复用 Android UI 库（Gradle composite build）
├── gradle/                # Version Catalog 与 wrapper
├── LICENSES/              # 第三方许可证全文
├── _re/                   # 逆向、抓包与验证产物（不参与构建）
├── THIRD_PARTY_LICENSES.md
└── README.md
```

**数据流**：`OasisApp` 负责页面状态与导航；`OasisViewModel` 持有 `OasisUiState` / `OasisLoginState`，通过 `OasisApi`、`OasisSession`、`OasisDeviceStore`、`OasisLocalDatabase`、`OasisUpdateInstaller` 协调数据；各业务页面只消费不可变状态并回调 ViewModel。

---

## 技术栈

| 类别 | 组件 |
|---|---|
| 语言与构建 | Kotlin 2.5.0、Android Gradle Plugin 9.5.3、Gradle 9.9.4 |
| UI | Jetpack Compose BOM 2026.12.00、Material 3 Expressive、Miuix、Compose Fluent、Glasmio、`uihelper` |
| 网络 | OkHttp 4.12.0、Gson 2.11.0 |
| 本地存储 | SQLite（`SQLiteOpenHelper`）、SharedPreferences |
| 相机与扫码 | CameraX 1.3.1、ML Kit Barcode Scanning 17.2.0 |
| 支付 | 支付宝 SDK 15.8.16（免密签约 / 支付） |
| 测试 | JUnit 4.13.2（JVM 单元测试） |
| Android SDK | `compileSdk = 37.2`、`targetSdk = 37`、`minSdk = 29` |

---

## 环境要求与构建

### 环境

- JDK 21
- Android SDK Platform 37.2
- 无需额外配置 `uihelper`，根工程通过 composite build 直接引入 `uihelper/`

### 常用命令

```powershell
$env:JAVA_HOME = "<JDK 21 路径>"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

# Debug APK
.\gradlew.bat :app:assembleDebug

# 单元测试
.\gradlew.bat :app:testDebugUnitTest

# 构建 + 测试
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

产物路径：`app/build/outputs/apk/debug/app-debug.apk`。

### 设备安装与调试

```powershell
adb connect <DEVICE_HOST>:<PORT>
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am force-stop uno.skkk.oasis
adb shell am start -n uno.skkk.oasis/.MainActivity
```

> 本地开发环境为 Redroid 13（API 33）+ GPU 加速；GPU 攻关记录、补丁与回滚方式见 [`_re/redroid/GPU_ACCEL.md`](_re/redroid/GPU_ACCEL.md)。

---

## 核心实现

### 认证与失效处理

- `OasisSigner`：登录/积分 keyed BLAKE3 签名，30 秒时间桶；`OasisServerClock` 使用响应 `Date` 头校准。
- `OasisApi`：统一请求头、错误解析与 `isAuthExpiredResponse()` 判定；`OasisAuthBus` 广播登录失效事件。
- `OasisViewModel.handleAuthExpired()`：清除 token、重置主状态、保留本地设备数据、切回登录页并写入登录提示。

### 更新状态机

```text
检查更新 → 下载到 cacheDir/updates（进度）→ 校验 ZIP 头
       → PackageInstaller 会话 → 提交后删除本地缓存
       → 系统安装结果广播（成功/取消/失败）→ Toast + 记录结果
       → 下次启动核对版本并清理残留缓存
```

- 版本核对：`OasisUpdateChecker.isNewerVersion()`；语义版本比较与 ABI 选择。
- 缓存清理：`OasisUpdateInstaller.cleanupCache()`；启动、安装会话提交与终端结果均会清理。

### 订单排序与状态

- 接口返回的订单在 `OasisApi.fetchOrdersPage()` 与 `OasisViewModel` 中统一调用 `OasisOrderPolicy.sortedNewestFirst()`。
- 排序键：`ctime` 倒序（若缺失则 `utime`），并列按 `utime`、`id` 倒序。
- 服务端偶发将旧取消单置于列表首项，客户端强制重排修正，不影响服务端分页与状态总数。

### 本地存储

| 存储 | 内容 |
|---|---|
| `oasis.db`（SQLite） | 设备分组、分组映射、设备备注、置顶顺序、迁移标记 |
| `oasis_prefs`（SharedPreferences） | 登录 token、用户信息、免责声明确认、自动检查更新、外观配置、桌面小部件参数、钱包排序 |
| `oasis_update_prefs` | 待安装版本、安装结果与提示消息 |
| 应用 `cacheDir/updates` | 更新 APK 临时缓存（提交安装会话后删除） |

---

## 测试

共 **16 个测试类 / 48 项 JVM 单元测试**，全部通过。

| 测试类 | 覆盖内容 |
|---|---|
| `OasisSignerTest` | 登录/积分签名、多 chunk keyed BLAKE3 向量 |
| `OasisUpdateCheckerTest` | 语义版本比较、ABI 选包、镜像与资源地址改写 |
| `OasisUpdateInstallerTest` | 更新缓存文件名校验、APK ZIP 头校验、待安装版本核对 |
| `OasisSessionAuthTest` | `code=-99` / HTTP 401 登录失效识别 |
| `OasisOrderPolicyTest` | 订单状态/退款方向/支付与取消门槛、支付方式/类别映射、创建时间倒序排序 |
| `OasisMissionPolicyTest` | 任务进度、SSV、直领与网页任务策略 |
| `OasisWebTaskTest` | H5 任务 URL 组装 |
| `OasisPayChannelTest` | 官方支付渠道响应解析 |
| `OasisPaymentSetupTest` | 收款账户 `cas`、签约渠道、签约参数解析 |
| `OasisDeviceFilterTest` | 分组、搜索、置顶排序与字段匹配 |
| `OasisDeviceControlPolicyTest` | 在线/离线、运行/停止、缺失状态与重复操作门槛 |
| `OasisClientVersionTest` | 伪装版本号校验与商店 HTML 解析 |
| `OasisWaterEstimateTest` | 用水估算与格式化 |
| `OasisLegalPageTest` | 隐私协议/用户协议应用内地址与标题 |
| `OasisAppearanceTest` | 主题色方案、色彩规范回退、选项对齐 |
| `QrParserTest` | 设备二维码解析 |

---

## 版本规范与发布

| 项目 | 值 |
|---|---|
| `versionName` | `3.0.0`（正常语义版本，不带后缀） |
| `versionCode` | `300`（沿用旧 Oasis `2.1.2 → 212` 的三位规则） |
| 构建号 | 14 位构建时间戳 `BUILD_TIMESTAMP`（`yyyyMMddHHmmss`） |
| 构建时间 | `BUILD_TIME_TEXT`（`yyyy-MM-dd HH:mm:ss`） |
| 关于页字段 | Oasis App / 版本号 / 构建号 / 构建时间 / 框架 `Kotlin · Compose` / 作者 `Kou-JunHao` / UI 库 |

- 发布通过 GitHub Releases 分发；APK 需按 ABI 构建并命名，应用内更新按 `isNewerVersion()` 判断更新。
- 当前分支未 push；发布前请确认 `versionName` / `versionCode` 递增并同步更新本 README 与 Release Notes。

---

## 分支策略

当前仓库已整理为以 `main` 为唯一活跃开发分支：

| 引用 | 用途 |
|---|---|
| `main` | 当前 Kotlin + Jetpack Compose 主分支（唯一活跃开发分支） |
| tag `archive/flutter-2.1.2` | 旧 Flutter 独立客户端归档（原 `flutter` 分支） |

- 参考源码、抓包、逆向产物保留在 `_re/`（不参与构建）。
- `kotlin-compose` 与 `flutter` 旧分支已清理；历史仍可通过 tag 与提交记录追溯。

---

## 已知限制

- 报修工单（`ord/*`）、我的工单尚未移植。
- 推送通知暂无官方推送 SDK 接入；多设备类型详情（门锁、考勤、BLE 等）未覆盖，当前账号以水控/直饮机为主。
- 官方 3.1.11 未提供修改手机号、上传头像接口，相关字段以官方返回为准。
- 服务端积分/广告策略与版本校验可能随官方升级变化；SSV 视频任务 `1705776998` 当前仍无法通过客户端直领。
- Redroid GPU 加速环境：SurfaceFlinger 仍为软件合成；修改 GPU 配置前请阅读 `_re/redroid/GPU_ACCEL.md` 并保留回滚脚本。

---

## 贡献者与致谢

### 项目贡献者

| 贡献者 | 贡献 |
|---|---|
| [Kou-JunHao](https://github.com/Kou-JunHao) | 作者，客户端与接口维护 |
| [HHHHHHHHHELLO](https://github.com/HHHHHHHHHELLO) | 设备分组功能贡献（PR #7） |
| [KynixInHK](https://github.com/KynixInHK) | 项目初始化与文档 |
| [XiaoTong6666](https://github.com/XiaoTong6666) | [uihelper](https://github.com/XiaoTong6666/uihelper) 多风格组件库 |
| [eltavine](https://github.com/eltavine) | DuckDetector 主题令牌与贡献者墙组件参考 |

### 参考项目

- **DuckDetector / uihelper** — Apache-2.0；主题令牌、字体、自适应组件与贡献者墙来源。
- **[KernelSU](https://github.com/tiann/KernelSU)** — GPL-3.0；Miuix 风格视觉与交互参考（未复制源码）。
- **[life-798](https://github.com/nocookies111/life-798)** — MIT；积分任务、签到、签名协议参考。
- **[anti-ad-ilife-798](https://github.com/KynixInHK/anti-ad-ilife-798)** — MIT；项目思路参考。
- 完整第三方依赖与许可证见 [`THIRD_PARTY_LICENSES.md`](THIRD_PARTY_LICENSES.md) 与 [`LICENSES/`](LICENSES/)。

---

## 许可与免责声明

- 本项目原创代码采用 [Anthropic-Excluded Software License (AESL) v1.0](LICENSE)（MIT 风格许可，但明确排除 Anthropic 与 Claude 对软件的使用、修改、分析或再分发）；`uihelper/`、第三方依赖及参考项目仍分别遵循其原有许可证。
- 本项目为非官方第三方客户端，与「慧生活798」官方无任何关联；仅供学习、研究与个人使用，不得用于商业用途。
- 使用本项目产生的任何后果由使用者自行承担；请妥善保管账号凭据，不要与他人分享。
- 应用仅访问官方接口完成用户主动操作，不收集或上传个人敏感信息到第三方服务器。

> AESL v1.0 原文与条款说明：<https://github.com/xullul/anthropic-excluded-license>
