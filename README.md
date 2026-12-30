# Oasis

> 面向 Android 的第三方客户端 · Kotlin + Jetpack Compose 原生实现

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/) [![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose) [![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/) [![Version](https://img.shields.io/badge/version-3.0.0-blue)](https://github.com/Kou-JunHao/Oasis-App/releases) [![License: AESL 1.0 (No Claude)](https://img.shields.io/badge/license-AESL%201.0%20%28No%20Claude%29-crimson)](LICENSE)

Oasis 是面向「慧生活798」账号的无广告控制客户端，包名 `uno.skkk.oasis`。当前 `main` 分支为 Kotlin + Jetpack Compose 原生实现，覆盖设备管理、钱包积分、订单支付、多风格界面、应用内更新与桌面小部件。

> 本项目为非官方客户端，与「慧生活798」官方无任何关联，仅供学习与研究使用。

## 功能特性

### 账号与安全

- 图形验证码 + 短信验证码登录；验证码按原始 `120×40` 比例完整显示，不裁剪字符。
- 登录、积分提交使用 keyed BLAKE3 签名，基于响应 `Date` 头校正服务器时钟。
- 登录态保存在 `oasis_prefs`；任意接口返回 `code=-99` 或 HTTP `401` 时自动清理登录态、回到登录页，并给出页面提示与浮层 Toast。
- 登录页右上角可直接进入「更新与镜像」，未登录也能检查更新。
- 账号页支持修改昵称、交易密码设置/修改、短信重置交易密码、积分抵扣开关、重新读取账号信息。
- 支付宝免密签约/解约，以及收款账户（`cas`）查看与支付宝账户修改。

### 设备管理

- 状态 Hero 卡片与分组列表；分组、备注、置顶顺序持久化到本地 SQLite。
- 分组 + 搜索（备注/名称/ID/地址）组合筛选，置顶记录按最近置顶排序且不绕过分组与搜索。
- 在线设备启动/停止：乐观更新、API 失败回滚、最多 6 次确认轮询（700ms）；操作互斥，防止重复提交。
- 15 秒前台列表轮询；详情页 5 秒轮询累计水量、流速、脉冲、工作模式、错误码与分路。
- 手输设备 ID 或 CameraX + ML Kit 扫码添加；二次确认删除；可设为桌面小部件/快捷磁贴默认设备。

### 钱包、积分与任务

- 钱包概览、水卡列表/明细、充值、积分明细、积分兑换、用水估算。
- 每日签到独立二级页：7 天签到日历、连签奖励、水卡/快捷签到。
- 任务中心独立二级页，与官方任务列表同步并按特别/每日任务分区：
  - `popsreen`：一键领取 +10（每日 3 次，无需观看广告）。
  - `yuyuetui_2/3`：应用内 H5 页面，通过 `harmonyAndroidScore` JS 桥完成后刷新。
  - `1705776998`：仅认 SSV 广告回调，当前不可直领。
  - `mm_yuanwei`：需在官方 App 完成。
- 任务提交与每日签到共享 30 秒提交冷却。

### 订单与支付

- 订单状态筛选与分页：全部、未付款、待确认、已付款、付款失败、核算中、已取消。
- 所有订单统一按创建时间 `ctime` 倒序（最新在前，缺失回退 `utime`）；刷新、筛选、加载更多后重新排序，避免旧取消单或状态变更单被顶到最前。
- 订单列表展示类别图标、更新时间、官方支付方式、金额与状态（退款 `dir=2` 显示“已退款/退款中”）。
- 详情页展示商品明细、优惠、实付、商户、设备、备注与时间；未付款订单支持官方渠道查询与支付宝支付，待确认/失败订单支持确认支付状态；取消订单仅限正向未付款/待确认状态。

### 支持、关于与支持作者

- 设置页拆分为三个独立二级入口：
  - **支持**：帮助与在线客服、隐私协议、用户协议。
  - **关于**：Oasis App、版本号、构建号、构建时间、框架、作者、UI 库，以及开源许可、免责声明。
  - **支持作者**：支付宝收款码、微信收款码、Buy Me a Coffee，以及贡献者头像墙。
- 隐私协议、用户协议、帮助 FAQ 与在线客服均通过应用内 WebView 打开并逐级返回，不跳外部浏览器。
- 贡献者墙移植自 DuckDetector：六边形头像排布，支持拖动、双指缩放、惯性回弹与边缘渐隐；点击头像查看简介、角色标签与 GitHub 链接。

### 外观与多风格

四套风格均由原生组件库渲染：

| 风格 | 原生库 | 特性 |
|---|---|---|
| Material | Material 3 Expressive + `materialkolor` | 大标题顶栏、分段列表卡片、9 种调色方案、Material 2021/2025 ColorSpec、动态取色 |
| MIUIX | `top.yukonga.miuix.kmp` | OS4 玻璃顶栏与悬浮底栏，可切 OS3 |
| Fluent | Compose Fluent | WinUI 3 / Fluent 2，亚克力顶栏与冷雾 Mica |
| Glasmio | Glasmio | 液态玻璃材质、原生分组背景、折叠大标题与玻璃底栏 |

- 二级页统一使用 uihelper `DetailPageHost` 原生宿主与返回逻辑；页面只保留标题、状态、短文案和操作按钮。
- 单行列表项不预留第二行高度；瞬时提示统一使用浮层 Toast；WebView 页面关闭材质/模糊叠层。
- 预测性返回：Android 14+ 可在「外观与主题 → 导航与手势」动态开关；Android 13 由 Manifest 固定启用。

### 更新与桌面能力

- GitHub Release 检查（语义版本比较、按 ABI 选包），支持官方源、gh-proxy、自定义镜像与失败回退。
- OkHttp 下载到私有 `cacheDir/updates` 并显示进度；安装前检查未知来源权限，使用 `PackageInstaller` 会话安装，提交后立即删除本地缓存。
- 通过显式 `PendingIntent` 接收成功/取消/冲突/不兼容/无效包等安装结果；应用存活时 Toast 提示，自更新进程被杀时下次启动核对版本并清理缓存。
- 桌面小部件、快捷设置磁贴、接水监测前台服务（10 秒用量轮询 / 30 秒积分结算）。

## 架构

```text
Oasis/
├── app/
│   ├── src/main/java/uno/skkk/oasis/
│   │   ├── data/         # 网络、签名、会话、SQLite、更新、镜像与策略
│   │   ├── ui/           # OasisApp 导航、OasisViewModel、UiState
│   │   ├── ui/screens/   # 业务页面与可复用 Compose 组件
│   │   ├── ui/theme/     # 四风格主题、令牌、字体与形状
│   │   └── widget/       # 小部件、快捷磁贴、前台服务
│   ├── src/main/res/     # 图标、收款码、小部件资源
│   └── src/test/         # JVM 单元测试
├── uihelper/             # 可复用 Android UI 库（Gradle composite build）
├── gradle/               # Version Catalog 与 wrapper
├── LICENSES/             # 第三方许可证全文
├── _re/                  # 逆向、抓包与验证产物（不参与构建）
└── THIRD_PARTY_LICENSES.md
```

**状态与数据流**：`OasisApp` 管理页面状态与导航；`OasisViewModel` 持有 `OasisUiState` / `OasisLoginState`，通过 `OasisApi`、`OasisSession`、`OasisDeviceStore`、`OasisLocalDatabase`、`OasisUpdateInstaller` 协调数据；页面只消费不可变状态并回调 ViewModel。

### 本地存储

| 存储 | 内容 |
|---|---|
| `oasis.db`（SQLite v1） | 设备分组、分组映射、设备备注、置顶顺序、迁移标记 |
| `oasis_prefs` | 登录态、免责声明确认、更新开关、外观配置、小部件参数、钱包排序 |
| `oasis_update_prefs` | 待安装版本、安装结果与提示消息 |
| `cacheDir/updates` | 更新 APK 临时缓存（提交安装会话后删除） |

## 技术栈

| 类别 | 组件 |
|---|---|
| 语言与构建 | Kotlin 2.5.0、AGP 9.5.3、Gradle 9.9.4 |
| UI | Compose BOM 2026.12.00、Material 3 Expressive、Miuix、Compose Fluent、Glasmio、uihelper |
| 网络与存储 | OkHttp 4.12.0、Gson 2.11.0、SQLite、SharedPreferences |
| 相机与支付 | CameraX 1.3.1、ML Kit Barcode Scanning 17.2.0、支付宝 SDK 15.8.16 |
| 测试 | JUnit 4.13.2 |
| Android SDK | `compileSdk = 37.2`、`targetSdk = 37`、`minSdk = 29` |

## 构建与测试

环境要求：JDK 21、Android SDK Platform 37.2；`uihelper/` 通过 composite build 自动引入。

```powershell
$env:JAVA_HOME = "<JDK 21 路径>"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

# 构建 Debug APK 并运行单元测试
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest

# 安装到设备
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n uno.skkk.oasis/.MainActivity
```

- Debug APK：`app/build/outputs/apk/debug/app-debug.apk`
- 测试规模：**16 个测试类 / 48 项 JVM 单元测试**，覆盖签名、更新检查与安装状态、登录失效识别、订单策略与排序、任务策略、设备筛选与启停门槛、伪装版本、支付渠道与签约解析、二维码解析、主题配置等。
- 本地开发验证环境为 Redroid 13（API 33）；GPU 加速记录见 [`_re/redroid/GPU_ACCEL.md`](_re/redroid/GPU_ACCEL.md)。

## 版本与分支规范

### 版本规范

- `versionName = 3.0.0`（正常语义版本，不带后缀），`versionCode = 300`（沿用旧版 `2.1.2 → 212` 的三位规则）。
- 构建时由 Gradle 生成 14 位 `BUILD_TIMESTAMP`（`yyyyMMddHHmmss`）与 `BUILD_TIME_TEXT`，并在「关于」页展示。
- 发布使用语义化版本 tag：当前 `v3.0.0`，历史版本 `v2.1.2` 等。

### 分支策略（GitHub Flow）

| 引用 | 用途 |
|---|---|
| `main` | 唯一长期分支，保持可构建、可发布；发布提交打 `vX.Y.Z` annotated tag |
| `feat/<topic>` | 新功能短分支，从 `main` 创建，通过 PR 合并后删除 |
| `fix/<topic>` | 缺陷修复短分支 |
| `docs/<topic>` / `chore/<topic>` | 文档、构建与维护类改动 |
| `vX.Y.Z` tag | 发布归档；旧 Flutter 版本保存在 `v2.1.2` 及历史提交中 |

- 不保留长期 `develop`、`kotlin-compose`、`flutter` 分支；旧代码通过 tag 与提交历史追溯。
- 提交信息遵循 Conventional Commits（`feat(app):`、`fix(ui):`、`docs:`、`chore(license):` 等）。

> 本地 `main` 当前领先 `origin/main`，且远端仍保留已合并的历史分支 `group`；需在有推送权限时统一推送并清理远端分支。

## 贡献者

### 项目维护与代码贡献

| 贡献者 | 主要贡献 |
|---|---|
| [Kou-JunHao](https://github.com/Kou-JunHao) | 项目作者与维护者。负责 Kotlin + Jetpack Compose 重写、接口与 keyed BLAKE3 签名、登录失效处理、设备/钱包/积分/订单模块、更新与安装流程、四套 UI 风格适配及支持与作者页面。 |
| [HHHHHHHHHELLO](https://github.com/HHHHHHHHHHELLO) | 设备分组功能贡献（PR #7，提交名 `feiping`）：设备分组数据模型、分组管理界面与筛选交互。 |
| [KynixInHK](https://github.com/KynixInHK) | 项目早期初始化与 README 维护；[anti-ad-ilife-798](https://github.com/KynixInHK/anti-ad-ilife-798) 项目思路参考。 |

### 开源组件与参考项目（致谢，不属于项目贡献者）

| 项目 | 说明 |
|---|---|
| [XiaoTong6666/uihelper](https://github.com/XiaoTong6666/uihelper) | Apache-2.0。多风格 UI 抽象库，提供 Material/MIUIX/Fluent/Glasmio 自适应外壳、设置组件、详情页宿主与 SF Symbols 图标映射。 |
| [eltavine/DuckDetector](https://github.com/eltavine/Duck-Detector-Refactoring) | Apache-2.0。主题令牌、字体、形状与自适应组件来源；「支持作者」页贡献者头像墙移植自其实现。 |
| [tiann/KernelSU](https://github.com/tiann/KernelSU) | GPL-3.0。Miuix（OS4）视觉与交互参考。 |
| [nocookies111/life-798](https://github.com/nocookies111/life-798) | MIT。积分任务、签到、积分提交流程与 keyed BLAKE3 签名协议参考。 |
| [KynixInHK/anti-ad-ilife-798](https://github.com/KynixInHK/anti-ad-ilife-798) | MIT。项目思路与接口实现参考。 |

欢迎通过 Issue 反馈问题或提交 Pull Request。提交前请确保 `:app:assembleDebug` 与 `:app:testDebugUnitTest` 全部通过，并遵守项目许可证条款。

## 已知限制

- 报修工单（`ord/*`）、我的工单尚未移植；未接入官方推送通知；门锁、考勤、BLE 等多设备类型详情未覆盖。
- 官方 3.1.11 未提供修改手机号、上传头像接口，相关字段以官方返回为准。
- SSV 视频任务 `1705776998` 目前不可直领；服务端策略与版本校验可能随官方升级变化。
- Redroid GPU 加速环境中 SurfaceFlinger 仍为软件合成；修改 GPU 配置前请阅读 [`_re/redroid/GPU_ACCEL.md`](_re/redroid/GPU_ACCEL.md) 并保留回滚脚本。

## 许可

- 本项目原创代码采用 [Anthropic-Excluded Software License (AESL) v1.0](LICENSE)（MIT 风格，明确排除 Anthropic 与 Claude 对软件的使用、修改、分析或再分发）。
- `uihelper/`、第三方依赖与参考项目仍分别遵循其原有许可证；完整清单见 [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) 与 [LICENSES/](LICENSES/)。
- 本项目为非官方客户端，仅供学习、研究与个人使用，不得用于商业用途；使用产生的一切后果由使用者自行承担。
