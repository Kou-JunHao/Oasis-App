# Oasis（Kotlin + Jetpack Compose）

Oasis 是一个无广告的简洁控制客户端，包名 `uno.skkk.oasis`。当前 `kotlin-compose` 分支为 Kotlin + Jetpack Compose 原生重写版本，后续将并入 `main`。

## 分支规范

| 分支 | 内容 | 根目录工程 |
|---|---|---|
| `main` | Kotlin + Jetpack Compose 主分支 | Compose 工程（`app/`、`gradle/`、`uihelper/` 等） |
| `kotlin-compose` | Compose 开发分支（当前） | 同上 |
| `flutter` | 旧 Flutter 独立分支 | Flutter 工程（`lib/`、`pubspec.yaml`、`android/` 等） |

各分支根目录只保留本技术栈的工程文件；参考源码与抓包分析产物不随分支提交。

## 四套真实 UI 库

四套外观均由各自原生组件库渲染，不使用自绘仿制主题：

| 风格 | 原生库 | 说明 |
|---|---|---|
| Material | `androidx.compose.material3` 1.6.0-alpha03 + `MaterialExpressiveTheme` + `materialkolor` 6.1.0 | Material 3 Expressive：大标题可收起 `LargeFlexibleTopAppBar`、`ShortNavigationBar`、无外层底卡的 `SegmentedListItem` 分段卡片、实时主题预览 + 色块 + 连接式 `ToggleButton`；支持 9 种 PaletteStyle、Material 2021/2025 ColorSpec 与莫奈动态取色 |
| MIUIX | `top.yukonga.miuix.kmp` 0.9.5-rc06（经 `uihelper` 引入） | KernelSU 同款 Miuix：OS4 实时玻璃顶栏与悬浮胶囊底栏，可切 OS3 |
| Fluent | `io.github.compose-fluent:fluent-android` 0.2.0-SNAPSHOT | WinUI 3 / Fluent 2，支持冷雾 Mica |
| Glasmio | `io.github.neoruaa.glasmio` 0.1.7 | 液态玻璃材质、折叠大标题、玻璃底栏 |

自适应外壳、外观令牌与设置组件复用了 DuckDetector 的 `uihelper` 子模块（Apache-2.0，已 vendored 到 `uihelper/`）。MIUIX 视觉与交互对照 [KernelSU](https://github.com/tiann/KernelSU) Manager（仅作参考，未复制其源码）。

## 技术栈与构建

- Android Gradle Plugin 9.5.3、Gradle 9.9.4、Kotlin 2.5.0、Compose BOM 2026.12.00
- `compileSdk = 37`（minor 2）、`targetSdk = 37`、`minSdk = 29`
- `uihelper` 以 Gradle composite build 引入；`uihelper/gradle/sfcompose-plugin` 的 Java toolchain 从 17 调整为 21（本仓库仅提供 JDK 21）
- 需要 JDK 21 与 Android SDK Platform 37.2

```powershell
$env:JAVA_HOME = "<JDK 21 路径>"
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

生成 APK：`app/build/outputs/apk/debug/app-debug.apk`。

## 已实现功能

- **登录**：图形验证码完整等比显示（`ContentScale.Fit`，不裁剪左右字符）+ 短信验证码 + 3.1.10+ keyed BLAKE3 登录签名（服务器时间校正）；登录态保存在 `oasis_prefs`，兼容本地 token 注入验证；登录页右上角可进入「更新与镜像」设置（自动检查、镜像源、手动检查更新，无需登录）；任意官方接口返回 `code=-99` 或 HTTP 401 时统一经 `OasisAuthBus` 清理登录态、回到登录页，并在登录页保留「登录状态已过期，请重新登录」提示同时弹出浮层 Toast
- **设备**：状态 Hero 卡片与分组列表；设备行紧凑布局（状态色点 + 在线/运行中/离线文字与“设备名（备注存在时）+ 地址”同行，不显示端点/厂商名，单行标题、48dp 操作热区；仅运行中设备使用高亮停止按钮，待机启动使用 tonal/次级按钮）；**启动/停止状态机**：仅在线设备可操作（离线禁用，缺失运行状态按旧版视为未运行可启动），点击即乐观更新，API 失败回滚原状态；成功后最多 6×700ms 轮询确认设备真实 `running` 状态，超时保留乐观状态并等 15 秒轮询校正；操作期间标记 busy、阻止重复点击和其它刷新覆盖，成功/等待提示 3 秒后自动清除；筛选与旧版 Oasis 对齐：分组 + 本地搜索（备注/名称/ID/地址）AND 组合，置顶记录按最近置顶优先排在前面且不能绕过分组/搜索，Hero 统计跟随当前可见列表；列表在线/运行状态、15 秒前台轮询；本地设备分组的新增/重命名/删除/筛选、备注（≤30 字）、置顶；详情页 5 秒轮询（累计出水量、实时流速、脉冲、工作模式、错误码、付费方式、分路）；手输设备 ID 添加、CameraX + ML Kit 扫码添加、二次确认删除；可设为桌面小部件/快捷磁贴默认设备
- **钱包与积分**：钱包页改为概览（积分 Hero、常用功能、水卡总览入口）；每日签到独立二级页（7 天签到日历、连签奖励、水卡/快捷签到）；任务中心独立二级页（与官方 `mission-lst` 同步，按 `apply` 分特别/每日任务，显示官方进度与完成方式：SSV `1705776998` 暂不可用，`popsreen` 支持一键直接领取（无需观看广告，任务列表与详情均一键触发，不再弹二次确认；服务端固定 +10，每日 3 次，与签到共享 30 秒提交冷却，当前账号今日已满显示“明天再来”），`yuyuetui_2/3` 在应用内打开官方 H5 页面并通过 `harmonyAndroidScore` JS 桥完成后刷新，`mm_yuanwei` 需官方 App）；积分明细与可自定义比例的用水估算、积分兑换、水卡列表、水卡明细（线上/线下 × 现金/赠送）与排序、充值均为独立二级页面
- **订单（对齐官方账单 API）**：`bill/lst-owner` 服务端 `status` 筛选与分页（全部/未付款/待确认/已付款/付款失败/核算中/已取消，`size` 作为筛选后的总数），切换筛选直接重载第 0 页并支持继续加载；列表显示订单类别图标（充值/设备消费/退款等）、更新时间、官方 `PaymentType` 支付方式名称、金额与状态（含退款方向 `dir=2` 显示“已退款/退款中”）；详情页 `bill/view-full` 展示商品明细/优惠/实付、订单类型、支付方式、商户、设备、备注、创建/更新时间；未付款正向订单可通过官方 `bill/pay/channels` 查询支付渠道并用 `trans/prepay/21` 发起支付宝支付，待确认/付款失败订单提供“确认支付状态”刷新；取消订单仍走旧 `bill/cancel`（仅正向未付款/待确认可取消）；`ord/*` 属于报修工单，仍列在“尚未移植”
- **更新**：GitHub Release 检查（语义版本比较、按 ABI 选择 APK）、GitHub 镜像源（官方 / gh-proxy 预设 + 自定义增删、选择持久化、失败回退、APK 下载地址镜像改写）、自动检查更新开关、更新说明弹窗（清理 Markdown 标记）；改为 OkHttp 下载到应用私有 `cacheDir/updates` 并显示进度百分比（不写公共 Download 目录）；安装前检查未知来源权限，使用 `PackageInstaller` 会话安装并复制 APK 入会话，提交后立即删除本地缓存；通过显式 `PendingIntent` 广播接收安装结果（成功 / 取消 / 冲突 / 不兼容 / 无效包 / 存储不足等），应用存活时直接显示结果 Toast，自更新进程被杀时下次启动用待安装版本与当前版本核对判定成功，并清理全部残留缓存；失败或取消可重新下载重试
- **桌面能力**：桌面小部件、快捷设置磁贴、接水监测前台服务（10 秒用量轮询 / 30 秒积分流水结算）及通知
- **本地存储（SQLite）**：新增 `OasisLocalDatabase`（`SQLiteOpenHelper`，`oasis.db`）：`device_groups` / `device_group_map` / `device_notes` / `pinned_devices` / `meta` 五张表；首次启动自动从旧 SharedPreferences JSON（`device_groups` / `device_group_map` / `device_notes` / `pinned_devices`）一次性迁移并写 `device_local_migrated=1`，迁移后设备分组/备注/置顶全部走 SQLite 事务写入；登录 token、外观主题、桌面小部件参数仍保留 SharedPreferences（兼容官方凭据注入与现有小部件）
- **外观与设置**：设置页顶部为可点击账号卡片（真实官方头像网络加载 + 昵称 + 手机号 + UID，移除了下方独立“账号”分组；头像加载失败回退昵称首字，钱包页顶部复用同一头像），下方为外观/更新与客户端/支持与关于分组；账号二级页支持：修改昵称（`POST /api/v1/acc/upt` `ModifyUserInfoParm.name`）、交易密码设置/修改（`newPayPwd`/`oriPayPwd`，6 位数字、密码输入遮蔽）、短信重置交易密码（`resetPayPwd=true`，带官方确认文案）、积分抵扣开关（`useScore` 0/1 并持久化到本地 `user_use_score`）、重新读取账号信息、退出登录；官方 3.1.11 没有修改手机号/上传头像的接口，手机号与头像以官方返回为准；四套真实 UI 库切换，应用内图标随 UI 风格映射到对应原生图标集（Material Icons / Miuix Symbols / Fluent Icons / Glasmio SF Symbols）
- **Miuix 二级页弹层修复**：`OverlayDropdownPreference` 依赖 `MiuixPopupHost`，主界面外壳只在主 tab 提供；`ComplianceScreen` 在 Miuix 下补充挂载 `MiuixPopupHost()`，修复主题页“UI 风格”等二级页下拉点击无反应的问题（可在 Miuix 与其它风格之间正常切换）
- **支付渠道**：新增 `fetchPayChannels`（`GET /api/v1/bill/pay/channels?id=`）解析官方 `channels`（type/name/desc/activity/imgUrl）与通用 `initiatePayment(orderId,type)`；充值流程创建账单后先按官方渠道确认支付宝可用再发起支付，订单详情未付款单同样使用该渠道
- **免密支付签约与收款信息**：解析 `acc/view-info` 的 `cas`（支付宝/银行卡收款信息）；账号页新增“支付与收款”分组——免密支付签约（`GET /api/v1/ui/app/acc-pgas?eid=` 查询渠道、`GET /api/v1/ui/app/sign-pga?eid=&type=20` 获取签约参数、调用支付宝 SDK `OpenAuthTask(BizType.Deduct)` 完成支付宝免密签约、`GET /api/v1/pga/unsign-owner` 解约，附《解约须知》链接）；收款信息（展示当前方式/状态/脱敏账号，支付宝类型支持修改姓名/账号，图形验证码 `/api/v1/captcha/` + 短信验证码 `POST /api/v1/acc/cac/code` + `POST /api/v1/acc/upt` `UpdateAccountSettingParm{smsCode,cas}` 保存；其他收款方式仅展示）
- **主题与视觉（Round 6）**：Material 对齐 KernelSU 的 M3 Expressive 结构——主界面使用可滚动收起的大标题顶栏、二级页使用 `LargeFlexibleTopAppBar`、设置组不再套 `TonalCardMaterial` 而由 `SegmentedListItem` 自身形成 2dp 间隙分段卡片、下拉项右侧采用主色文本、开关使用 Check/Close 图标；主题页提供实时手机预览卡、横向主题色块（含跟随系统取色）、连接式 Expressive 主题模式按钮、9 种调色方案与 Material 2021/2025 色彩规范。Fluent 设置组不再被 Material 底卡填满间隙，行间恢复页面背景色；Material 卡片默认容器为 `surfaceBright`。MIUIX 风格只显示 `OS4` / `OS3` 两项，不出现 KernelSU 字样
- **预测性返回手势**：AndroidManifest 启用 `android:enableOnBackInvokedCallback="true"`；主界面切换使用 `NavigationBackHandler`，二级页 `BackHandler` 正常响应返回。Android 14+ 在“外观与主题 → 导航与手势”提供“预测性返回手势”开关，移植 KernelSU 方案通过 `HiddenApiBypass` 动态修改 `ApplicationInfo.setEnableOnBackInvokedCallback` 并重建 Activity（Android 13 设备固定由 Manifest 启用，不显示该开关）
- **客户端伪装**：请求头 `ApplicationType: 1,1`、`VersionCode`、`User-Agent: Android_ilife798_<version>`；伪装版本号移植旧 Oasis 逻辑——用户自定义 > 原厂小米商店动态抓取（3.1.11，桌面 UA，5 秒超时）> 本地缓存 > 内置基线；失败进入 10 分钟冷却；启动时后台刷新，设置页可手动检查并显示来源/上次检查时间
- **版本与关于**：`versionName = 3.0.0`（去除 `-compose` 后缀），`versionCode = 300`（沿用旧 Oasis `2.1.2 → 212` 的三位规则）；构建时生成 14 位 `BUILD_TIMESTAMP`（`yyyyMMddHHmmss`）与 `BUILD_TIME_TEXT`；「支持与关于 → 关于」按旧版 Flutter 关于页展示：Oasis App / 版本号 / 构建号（构建时间戳，不再显示 versionCode）/ 构建时间 / 框架 `Kotlin · Compose` / 作者 `Kou-JunHao` / UI 库
- **合规与帮助**：首次启动免责声明（5 秒后可同意）；「支持与关于」下隐私协议、用户协议通过应用内 WebView 二级页打开（`LegalWebScreen`），开源许可、免责声明、帮助 FAQ（`/h5/data.json`）与在线客服（`sys/ticket` 后拼装官方客服页地址）全部通过应用内 WebView（`InAppWebScreen`）打开：顶部返回按钮与系统返回键逐级回到「帮助」→「支持与关于」，不再跳外部浏览器；支持作者入口、版本与 UI 库信息
- **全局 Toast**：新增 `OasisToastHost`（Compose `Popup` 浮层底部胶囊，自动消失、不占布局、不拦截返回/触摸）；积分领取/签到/冷却、账号修改、设备操作、订单取消、更新检查/下载/安装结果与登录失效提示统一走浮层 Toast，不再以页面内联 `InfoBanner` 挤动内容
- **二级页 UI 规范**：`ComplianceScreen` / `LegalWebScreen` 统一改用 uihelper `DetailPageHost` 原生宿主（Material `LargeFlexibleTopAppBar`、Miuix 原生 `TopAppBar`、Fluent 亚克力顶栏与居中返回按钮、Glasmio `GlasmioPageScaffold`/`PageTopBar` 玻璃返回按钮与原生 `groupedBackground` 分组背景）；开源许可用原生分组文本行、免责声明用原生可选中文本面板。WebView 页面在 Miuix/Fluent 下关闭材质/模糊叠层，避免 WebView 独立 Surface 被裁剪截断；Glasmio 底部导航为四个 tab 明确指定 SF Symbols（设备 `square.stack`、钱包 `square.3.layers.3d`、订单 `clock`、设置 `gearshape`），不再全部回退到 `square.stack`；「支持与关于」「外观与主题」在 Miuix/Fluent 下移除重复的 16dp 页面边距，图标与分组标题和设置首页对齐
- **测试**：`OasisSignerTest` 覆盖登录/积分签名及多 chunk keyed BLAKE3 向量；`OasisUpdateCheckerTest` 覆盖版本比较、ABI 选包、镜像 URL 与自定义镜像编码；`OasisUpdateInstallerTest` 覆盖更新缓存文件名校验、APK ZIP 头校验与待安装版本核对；`OasisSessionAuthTest` 覆盖 code -99 / HTTP 401 登录失效识别；`OasisWaterEstimateTest` 覆盖用水估算比例与格式化；`OasisClientVersionTest` 覆盖伪装版本号校验/商店 HTML 解析；`OasisMissionPolicyTest` 覆盖官方进度、SSV、直领与网页任务策略；`OasisWebTaskTest` 覆盖 H5 URL 组装；`OasisOrderPolicyTest` 覆盖官方订单状态/退款方向/支付与确认门槛及支付方式/类别映射；`OasisPayChannelTest` 覆盖官方支付渠道响应解析；`OasisPaymentSetupTest` 覆盖 cas 收款账户、签约渠道与签约参数解析；`OasisLegalPageTest` 覆盖隐私协议/用户协议应用内地址与标题；`OasisDeviceFilterTest` 覆盖分组/搜索/置顶排序及原始字段匹配；`OasisDeviceControlPolicyTest` 覆盖在线/离线、运行/停止、缺失 gene 与重复操作门槛；`OasisAppearanceTest` 覆盖主题色方案/色彩规范回退与选项对齐；`QrParserTest` 覆盖设备二维码解析（共 47 项）

## 尚未移植

- 提交工单/我的工单
- 推送通知（官方 API 未发现推送 SDK）、多设备类型详情（门锁、考勤、BLE 等，当前账号均为水控/直饮机）

## Redroid 硬件 GPU 加速状态

- **已在 `redroid14` 上线 hybrid+eglfix(s17)**：应用进程通过 Polygon（Mesa 24.0.8 Android no-DRM）+ Gallium D3D12 在宿主 RX 580 上渲染；SurfaceFlinger 仍使用 ANGLE SwiftShader 做软件合成。实测 Oasis 进程 `/proc/<pid>/maps` 含 `libgallium_dri.so`、`libd3d12core.so`、`amdxc64.so`、`libeglfix.so`，无 `libGLESv2_angle`。
- **关键修复**：格式矩阵定位 Mesa 拒绝 `GL_BGRA8_EXT` 内部格式 → `MESA_EXTENSION_OVERRIDE=-GL_EXT_texture_format_BGRA8888`；`libeglfix.so` 将直接符号引用的 `glEGLImageTargetTexture2DOES` 等 4 个入口正确转发到 Mesa 的 EGLImage 实现（此前解析到系统 ANGLE），并在 app 进程跳过会误杀共享 EGLDisplay 的 `eglTerminate`，使 systemui/launcher/Oasis 稳定。
- **Redroid 实测**：Oasis 3.0.0 多次冷启动、切换设备/钱包/设置页、静置 60 秒均稳定；systemui/launcher/Oasis PID 不变；KeyButtonDrawable/FATAL/glTexSubImage2D/EGL 12289/EGL_NOT_INITIALIZED/FBO 36054 计数全为 0；Oasis 登录态与官方 App 数据完好；截图 `_re/redroid/gpu/redroid14_s20_device.png`、`redroid14_s20_wallet.png`。
- **已知限制**：SF 仍为软件合成；若切换全 D3D12，错误计数也全为 0，但 `screencap` 全黑（RenderEngine 输出缺 GPU→AHB 写回，属后续问题）。app 进程跳过 `eglTerminate` 意味着 EGLDisplay 在进程生命周期内不销毁（退出即释放）。每次冷启动/zygote 重启后建议等 boot 完成 ≥20 秒再启动 Oasis（过早启动曾触发一次 HWUI BlobCache 时序 SIGFPE，稳定后 force-stop 重开即可）；一键回滚脚本：`/root/redroid/backups/redroid14_20261230_092225/rollback.sh`。
- 完整攻关过程、补丁、复现脚本与证据见 `_re/redroid/GPU_ACCEL.md`（§1–§20）。

## 参考项目与许可

- DuckDetector / `uihelper` — Apache-2.0；主题令牌、字体与自适应组件来源
- [KernelSU](https://github.com/tiann/KernelSU) — GPL-3.0；Miuix 风格参考
- [life-798](https://github.com/nocookies111/life-798) — MIT；积分任务/签到/签名协议参考
- [anti-ad-ilife-798](https://github.com/KynixInHK/anti-ad-ilife-798) — MIT；项目思路参考
- 其余依赖见 [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) 与 `LICENSES/`

本项目仅供学习和研究使用，不用于商业目的；所有后果由使用者承担。应用仅使用官方 API，不收集或上传个人敏感信息。
