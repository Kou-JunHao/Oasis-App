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
| Material | `androidx.compose.material3` 1.6.0-alpha03 + `MaterialExpressiveTheme` + `materialkolor` 6.1.0 | Material 3 Expressive，莫奈动态取色 |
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

- **登录**：图形验证码 + 短信验证码 + 3.1.10+ keyed BLAKE3 登录签名（服务器时间校正）；登录态保存在 `oasis_prefs`，兼容本地 token 注入验证
- **设备**：状态 Hero 卡片与分组列表；列表与在线/运行状态、启动/停止、15 秒前台轮询；本地设备分组的新增/重命名/删除/筛选、备注（≤30 字）、置顶、搜索（备注/名称/ID/地址）；详情页 5 秒轮询（累计出水量、实时流速、脉冲、工作模式、错误码、付费方式、分路）；手输设备 ID 添加、CameraX + ML Kit 扫码添加、二次确认删除；可设为桌面小部件/快捷磁贴默认设备
- **钱包与积分**：用户信息、多钱包余额（总余额/现金/赠送）、钱包明细（线上/线下 × 现金/赠送）、钱包排序与恢复默认；积分 Hero 卡片、每日签到、7 天签到日历与连签奖励规则、任务执行（`popsreen` 可提交，`1705776998` 需官方激励视频不直发，30 秒冷却）、积分明细与可自定义比例的用水估算（显示开关、基准金额/水量、恢复默认）；积分兑换到水卡余额（账单核对、待确认不重试）；钱包充值产品列表 + 支付宝订单/支付流程
- **订单**：分页与去重加载、按状态筛选（全部/未付款/待确认/已付款/订单失败/已取消）、订单详情（`bill/view-full`）、取消订单（仅未付款/待确认显示，二次确认；`bill/cancel` 为旧 Oasis 接口，当前账号没有可取消订单，仅完成逻辑与构建验证）
- **更新**：GitHub Release 检查（语义版本比较、按 ABI 选择 APK）、GitHub 镜像源（官方 / gh-proxy 预设 + 自定义增删、选择持久化、失败回退、APK 下载地址镜像改写）、自动检查更新开关、更新说明弹窗（清理 Markdown 标记）、DownloadManager 下载与安装器调用
- **桌面能力**：桌面小部件、快捷设置磁贴、接水监测前台服务（10 秒用量轮询 / 30 秒积分流水结算）及通知
- **外观与设置**：四套真实 UI 库切换，主题深浅/跟随系统、Material 动态取色与主题色、MIUIX OS3/OS4、Fluent 冷雾质感；伪装版本号（自定义 `VersionCode` / `User-Agent`，留空恢复 3.1.11）
- **合规与帮助**：首次启动免责声明（5 秒后可同意）、隐私协议、用户协议、开源许可、帮助 FAQ（`/h5/data.json`）、在线客服（`sys/ticket` 后打开官方客服页）、支持作者入口、版本与 UI 库信息
- **测试**：`OasisSignerTest` 覆盖登录/积分签名及多 chunk keyed BLAKE3 向量；`OasisUpdateCheckerTest` 覆盖版本比较、ABI 选包、镜像 URL 与自定义镜像编码；`OasisWaterEstimateTest` 覆盖用水估算比例与格式化；`OasisClientVersionTest` 覆盖伪装版本号校验；`OasisOrderPolicyTest` 覆盖订单取消状态门槛；`QrParserTest` 覆盖设备二维码解析（共 16 项）

## 尚未移植

- 提交工单/我的工单
- 推送通知（官方 API 未发现推送 SDK）、多设备类型详情（门锁、考勤、BLE 等，当前账号均为水控/直饮机）

## Redroid 硬件 GPU 实验状态

- 临时容器（5556）已验证：bionic 进程内 Polygon（Mesa 24.0.8 Android no-DRM）+ Gallium D3D12 可在宿主 RX 580 上真实渲染，`eglprobe` 回读正确；SurfaceFlinger 的 `GLES` 可报告 `Microsoft Corporation, D3D12 (Radeon RX 580 Series)`。
- 格式矩阵定位并规避了 Mesa 24.0.8 拒绝 `GL_BGRA8_EXT` 内部格式的问题：`MESA_EXTENSION_OVERRIDE=-GL_EXT_texture_format_BGRA8888` 消除了 Settings/launcher/Oasis 的 `glTexSubImage2D invalid texture level 0`。
- **混合路线（app 进程 D3D12 + SF 保持 SwiftShader）**：Settings/launcher 正常显示（`screencap` 1080x1920、218 色），真实 Oasis 3.1.11 APK 的 Splash/隐私弹窗画面可见；但 systemui 在 Mesa 注入下仍崩溃：`texspy` 已定位到 HWUI/Skia 在 `glEGLImageTargetTexture2DOES` 绑定的纹理上调用 `glTexSubImage2D`，Polygon/Mesa 的 CPU-staging DRIimage 纹理没有常规 level 0 存储，无法靠环境变量规避，需改 Mesa/Polygon 或隔离 systemui 注入。Oasis WebView 主界面全黑，全 D3D12 SurfaceFlinger 的 RenderEngine FBO 失败仍在，因此暂不能切换。
- 已额外验证：隐藏 GLES 扩展串（`GL_OES_EGL_image` / `GL_EXT_EGL_image_storage`）与让 Mesa `eglGetProcAddress` 对 EGLImage 入口返回 NULL 均不能阻止 Skia 走该路径（Skia 直接符号引用解析到系统 ANGLE 实现）；后续有效方向为在 Mesa/drisw 让 EGLImage 纹理支持 `glTexSubImage2D`（走 `__DRIimage` map/unmap 写入 staging），或按进程隔离 systemui 的 Mesa 注入。
- 因此 `redroid14` 保持原样（guest/SwiftShader + 数据卷未动），未切换为硬件 GPU；完整证据、补丁与复现脚本见 `_re/redroid/GPU_ACCEL.md`，截图见 `_re/redroid/gpu/hybrid_bgra_settings.png`、`oasis_3.1.11_splash_dialog_visible.png`。

## 参考项目与许可

- DuckDetector / `uihelper` — Apache-2.0；主题令牌、字体与自适应组件来源
- [KernelSU](https://github.com/tiann/KernelSU) — GPL-3.0；Miuix 风格参考
- [life-798](https://github.com/nocookies111/life-798) — MIT；积分任务/签到/签名协议参考
- [anti-ad-ilife-798](https://github.com/KynixInHK/anti-ad-ilife-798) — MIT；项目思路参考
- 其余依赖见 [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) 与 `LICENSES/`

本项目仅供学习和研究使用，不用于商业目的；所有后果由使用者承担。应用仅使用官方 API，不收集或上传个人敏感信息。
