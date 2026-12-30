# Oasis

> 简洁、无广告的「慧生活798」第三方 Android 客户端

[![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/) [![Version](https://img.shields.io/badge/version-3.0.2-blue)](https://github.com/Kou-JunHao/Oasis-App/releases) [![License: AESL 1.0 (No Claude)](https://img.shields.io/badge/license-AESL%201.0%20%28No%20Claude%29-crimson)](LICENSE)

Oasis 是一个界面清爽、没有广告的第三方校园用水客户端。你可以在这里管理饮水设备、查看水卡与积分、领取每日积分、核对订单，并按自己的喜好切换界面风格。

> 本项目为非官方客户端，与「慧生活798」官方无任何关联，仅供学习与研究使用。

## 界面截图

四套界面风格的主页：

| Material | MIUIX | Fluent | Glasmio |
|---|---|---|---|
| <img src="docs/screenshots/home-material.webp" width="220" alt="Material 风格主页" /> | <img src="docs/screenshots/home-miuix.webp" width="220" alt="MIUIX 风格主页" /> | <img src="docs/screenshots/home-fluent.webp" width="220" alt="Fluent 风格主页" /> | <img src="docs/screenshots/home-glasmio.webp" width="220" alt="Glasmio 风格主页" /> |

钱包页：

<img src="docs/screenshots/wallet-miuix.webp" width="300" alt="MIUIX 风格钱包页" />

> 截图使用虚构的演示数据，不代表真实账号信息。

## 它能做什么

### 设备管理

- 一眼看到在线设备和运行状态，在线设备可以直接启动或停止。
- 支持按分组查看、搜索设备、添加备注和置顶常用设备。
- 可以手动输入设备编号添加，也可以直接扫码添加。
- 支持把常用设备放到桌面小部件或快捷设置磁贴，接水更方便。

### 钱包与积分

- 查看水卡余额、充值、积分明细与积分兑换，还可以估算用水花费。
- 每日签到有 7 天签到日历和连签奖励。
- 任务中心会自动同步官方任务；需要打开网页完成的任务也能在应用内直接完成。
- 提交任务和签到共用 30 秒间隔，避免频繁请求。

### 订单与支付

- 订单支持按状态筛选和分页加载，新的订单会排在最前面，方便快速找到最近消费。
- 订单详情里可以看到商品、优惠、实付金额、支付方式和时间。
- 未付款订单可以直接在应用内用支付宝支付，也可以确认支付状态或取消订单。

### 支持与关于

- **支持**：帮助与在线客服、隐私协议、用户协议都在应用内打开，看完直接返回，不会跳到浏览器。
- **关于**：查看应用版本、构建信息与开源许可、免责声明。
- **支持作者**：可以通过支付宝、微信或 Buy Me a Coffee 支持作者，还能看到参与过这个项目的贡献者。

### 界面与体验

- 提供四种界面风格：Material、MIUIX、Fluent 和 Glasmio 液态玻璃，随时切换。
- 支持深色模式、主题色、动态取色，以及四套风格各自原生的图标和组件。
- 操作结果用悬浮提示展示，不会把页面内容顶来顶去。
- 登录过期会自动回到登录页并提示重新登录；登录前也可以直接检查更新。
- 支持应用内检查更新、下载安装并显示进度，可选择稳定版或 Pre 更新通道，装好后自动清理安装包。

## 设计原则

- **无广告**：没有开屏广告、横幅广告和弹窗广告。
- **简洁直接**：页面只保留必要的信息和操作，不堆砌说明文字。
- **原生体验**：每种界面风格都使用对应的原生组件库，而不是简单换色。
- **本地优先**：设备分组、备注和偏好保存在手机本地，登录信息只用于访问官方接口。

## 下载与使用

- 安装包可在 [GitHub Releases](https://github.com/Kou-JunHao/Oasis-App/releases) 获取。
- 使用「慧生活798」账号的手机号和验证码登录即可。
- 首次启动会展示免责声明，阅读并同意后进入应用。

## 开发

Oasis 使用 Kotlin 与 Jetpack Compose 开发，当前版本为 **3.0.2**。

需要 JDK 21 与 Android SDK 37.2，构建命令：

```powershell
$env:JAVA_HOME = "<JDK 21 路径>"
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

debug 安装包按 ABI 生成在 `app/build/outputs/apk/debug/`，release 安装包生成在 `app/build/outputs/apk/release/`。项目共有 58 项单元测试，欢迎通过 Issue 反馈问题或提交 Pull Request。

## 贡献者

感谢所有为 Oasis 提交代码、文档与建议的人：

| 贡献者 | 贡献 |
|---|---|
| [Kou-JunHao](https://github.com/Kou-JunHao) | 项目作者与维护者，负责客户端开发、功能设计与版本维护。 |
| [HHHHHHHHHELLO](https://github.com/HHHHHHHHHHELLO) | 贡献设备分组功能：分组管理、分组展示与筛选体验。 |
| [KynixInHK](https://github.com/KynixInHK) | 参与项目早期初始化与文档维护。 |

## 致谢

感谢以下开源组件库与参考项目：

### 界面组件

- [Jetpack Compose / Material 3](https://github.com/androidx/androidx)：Material 风格界面与 Compose 基础组件。
- [Miuix KMP](https://github.com/compose-miuix-ui/miuix)：MIUIX 风格界面组件。
- [Compose Fluent](https://github.com/compose-fluent/compose-fluent-ui)：Fluent 风格界面组件。
- [Glasmio](https://github.com/NEORUAA/Glasmio)：液态玻璃风格界面组件。
- [material-kolor](https://github.com/jordond/materialkolor)：Material 动态取色。
- [uihelper](https://github.com/XiaoTong6666/uihelper)：多风格界面统一封装与自适应组件。

### 其他组件

- [OkHttp](https://github.com/square/okhttp)：网络请求。
- [Gson](https://github.com/google/gson)：JSON 解析。
- [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines)：协程。
- [CameraX](https://developer.android.com/media/camera/camerax)：扫码相机。
- [ML Kit](https://developers.google.com/ml-kit/vision/barcode-scanning/android)：二维码识别。

### 参考项目

- [life-798](https://github.com/nocookies111/life-798)：积分任务与签到流程参考。
- [anti-ad-ilife-798](https://github.com/KynixInHK/anti-ad-ilife-798)：项目思路参考。

第三方许可文本见 [LICENSES/](LICENSES/)；各依赖与参考项目的许可证及版权声明保留在其源码与仓库中。

## 许可

本项目原创代码采用 [Anthropic-Excluded Software License (AESL) v1.0](LICENSE)——保留宽松的使用、修改与分发权限，但明确禁止 Anthropic 与 Claude 对软件的使用。

本项目仅供学习、研究与个人使用，不得用于商业用途；使用产生的一切后果由使用者自行承担。
