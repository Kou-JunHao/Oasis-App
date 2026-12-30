# 第三方开源库与参考项目许可

本文件对应 `kotlin-compose` 分支（Kotlin + Jetpack Compose 版本）。完整许可文本见 `LICENSES/`。

## Android / Kotlin 基础库

| 库 | 许可证 |
|---|---|
| androidx.compose（ui / foundation / material3 / material-icons-extended / runtime） | Apache-2.0 |
| androidx.activity:activity-compose、androidx.core:core-ktx、androidx.lifecycle:* | Apache-2.0 |
| Kotlin、kotlinx-coroutines-android | Apache-2.0 |
| com.squareup.okhttp3:okhttp | Apache-2.0 |
| com.google.code.gson:gson | Apache-2.0 |
| org.lsposed.hiddenapibypass:hiddenapibypass（Android 14+ 动态预测性返回开关） | Apache-2.0 |
| junit:junit（仅单元测试） | EPL-1.0 |

## 四套 UI 组件库

| 库 | 版本 | 许可证 | 项目 |
|---|---|---|---|
| top.yukonga.miuix.kmp（miuix-*，KernelSU 同款） | 0.9.5-rc06 | Apache-2.0 | https://github.com/compose-miuix-ui/miuix |
| androidx.compose.material3（Material 3 Expressive） | 1.6.0-alpha03 | Apache-2.0 | https://android.googlesource.com/platform/frameworks/support |
| io.github.compose-fluent:fluent-android | 0.2.0-SNAPSHOT | Apache-2.0 | https://github.com/compose-fluent/compose-fluent-ui |
| io.github.neoruaa.glasmio（glasmio-*） | 0.1.7 | Apache-2.0 | https://github.com/NEORUAA/Glasmio |
| com.materialkolor（material-kolor-* / material-color-utilities） | 6.1.0 | MIT（上游 material-color-utilities 为 Apache-2.0） | https://github.com/jordond/materialkolor |
| io.github.xiaotong6666:uihelper（vendored，含 glasmio-assets 插件） | 本地 composite build | Apache-2.0 | https://github.com/XiaoTong6666/uihelper |

## 派生与参考项目

### DuckDetector / uihelper 主题系统
- 项目：DuckDetector 参考源码（本地分析副本）
- 许可证：Apache-2.0，Copyright 2026 Duck Apps Contributor
- 来源：`core/designsystem/theme` 主题/令牌/字体文件（已重命名适配 Oasis）与 `uihelper` 子模块；版权头保留在各源文件中。

### KernelSU
- 项目：https://github.com/tiann/KernelSU
- 许可证：GPL-3.0
- 用途：仅参考 Miuix（OS4）视觉与交互（GlassTopAppBar、悬浮胶囊底栏、设置页分组等），未复制其源码。

### life-798 (WaterWidget)
- 项目：https://github.com/nocookies111/life-798
- 许可证：MIT，Copyright (c) 2026 nocookies111
- 参考：积分任务、每日签到、积分提交流程与 keyed BLAKE3 签名协议。

### anti-ad-ilife-798
- 项目：https://github.com/KynixInHK/anti-ad-ilife-798
- 许可证：MIT
- 参考：项目思路与接口实现。

### Oasis 旧版本
- 旧 Flutter 版与旧 Oasis-Android Kotlin 版作为功能、接口和协议参考；原实现与素材版权归项目作者所有。

## 许可证文本

- Apache-2.0：`LICENSES/Apache-2.0.txt`，亦见 https://www.apache.org/licenses/LICENSE-2.0
- BSD-3-Clause：`LICENSES/BSD-3-Clause.txt`
- EPL-1.0：`LICENSES/EPL-1.0.txt`
