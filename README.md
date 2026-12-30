# Oasis

> 面向 Android 的第三方客户端 · Kotlin + Jetpack Compose 原生实现

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Version](https://img.shields.io/badge/version-3.0.0-blue)](https://github.com/Kou-JunHao/Oasis-App/releases)
[![License: AESL 1.0 (No Claude)](https://img.shields.io/badge/license-AESL%201.0%20%28No%20Claude%29-crimson)](LICENSE)

Oasis 是面向「慧生活798」账号的无广告控制客户端，包名 `uno.skkk.oasis`。当前 `main` 分支为 Kotlin + Jetpack Compose 原生实现。

> 非官方客户端，与「慧生活798」官方无任何关联，仅供学习与研究使用。

## 功能概览

- **账号**：验证码登录、keyed BLAKE3 签名、登录失效自动回登录、昵称/交易密码/积分抵扣、支付宝免密签约与收款信息。
- **设备**：分组与搜索、备注/置顶、启动/停止状态机、详情轮询、扫码或手输添加、SQLite 本地存储。
- **钱包与积分**：水卡、充值、积分明细、签到、任务中心、积分兑换、用水估算；`popsreen` 支持一键领取（30 秒冷却）。
- **订单**：服务端状态筛选与分页，客户端统一按创建时间倒序；详情、支付宝支付、确认支付状态、取消订单。
- **支持与关于**：支持（帮助、在线客服、隐私协议、用户协议）、关于（版本与构建信息、开源许可、免责声明）、支持作者（支付宝/微信收款码、Buy Me a Coffee、贡献者墙）。
- **更新与桌面**：GitHub Releases 检查与镜像回退、应用内下载、`PackageInstaller` 安装与结果提示、缓存清理；桌面小部件、快捷磁贴、接水监测服务。

## 界面

四套外观均由原生组件库渲染：

| 风格 | 基础库 |
|---|---|
| Material | Material 3 Expressive + `materialkolor` |
| MIUIX | `top.yukonga.miuix.kmp` |
| Fluent | Compose Fluent |
| Glasmio | Glasmio（液态玻璃） |

- 二级页统一使用 `DetailPageHost` 原生顶栏与返回逻辑，页面只保留标题、状态、短文案和操作。
- 瞬时提示统一使用浮层 Toast；协议、帮助与客服页面在应用内 WebView 打开。
- 预测性返回、单行列表紧凑高度、四种风格的图标与边距均按各自规范适配。

## 架构

```text
Oasis/
├── app/                 Android 客户端
│   ├── src/main/java/uno/skkk/oasis/
│   │   ├── data/        网络、签名、会话、SQLite、更新与策略
│   │   ├── ui/          OasisApp 导航、ViewModel、UiState
│   │   ├── ui/screens/  业务页面与组件
│   │   ├── ui/theme/    四风格主题与令牌
│   │   └── widget/      小部件、磁贴、前台服务
│   └── src/test/        JVM 单元测试
├── uihelper/            可复用 Android UI 库（composite build）
├── gradle/              Version Catalog 与 wrapper
├── _re/                 逆向、抓包与验证产物（不参与构建）
└── LICENSES/            第三方许可证全文
```

技术栈：Kotlin 2.5.0、AGP 9.5.3、Gradle 9.9.4、Compose BOM 2026.12.00、OkHttp 4.12.0、SQLite；`compileSdk/targetSdk = 37`、`minSdk = 29`。

## 构建与测试

需要 JDK 21 与 Android SDK Platform 37.2。

```powershell
$env:JAVA_HOME = "<JDK 21 路径>"
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

- APK：`app/build/outputs/apk/debug/app-debug.apk`
- 测试：16 个测试类，共 48 项 JVM 单元测试（`.\gradlew.bat :app:testDebugUnitTest`）
- 安装：`adb install -r app\build\outputs\apk\debug\app-debug.apk`

## 版本与分支

- 版本：`versionName = 3.0.0`，`versionCode = 300`；构建号与构建时间由 Gradle 在编译时生成。
- 分支：`main` 为唯一活跃分支；旧 Flutter 版本归档为 tag `archive/flutter-2.1.2`。
- 参考分析与 GPU 验证记录保留在 `_re/`，不参与构建。

## 已知限制

- 报修工单、推送通知与更多设备类型详情尚未移植。
- 官方 3.1.11 未提供修改手机号/上传头像接口；SSV 视频任务当前不可直领。
- 服务端策略与版本校验可能随官方升级变化。

## 贡献者与许可

贡献者：Kou-JunHao、HHHHHHHHHELLO、KynixInHK，以及 [uihelper](https://github.com/XiaoTong6666/uihelper) 作者 XiaoTong6666、DuckDetector 作者 eltavine。

本项目原创代码采用 [Anthropic-Excluded Software License (AESL) v1.0](LICENSE)（MIT 风格，排除 Anthropic 与 Claude 的使用）；第三方依赖、`uihelper/` 与参考项目遵循各自原有许可证，详见 [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) 与 [LICENSES/](LICENSES/)。
