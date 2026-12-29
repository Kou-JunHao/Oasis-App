/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import io.github.xiaotong6666.uihelper.mode.ContentSpacingConfig
import io.github.xiaotong6666.uihelper.mode.LocalContentSpacingConfig

/**
 * Per-screen spacing presets for consumers that need to preserve their existing dimensions.
 * These values intentionally do not enforce a uniform spacing scale across screens.
 */
object UiContentSpacing {
    private val defaults = ContentSpacingConfig()
    val current: ContentSpacingConfig
        @Composable @ReadOnlyComposable
        get() = LocalContentSpacingConfig.current

    val MiuixHorizontal = defaults.miuixHorizontal
    val MaterialHorizontal = defaults.materialHorizontal
    val PageTop = defaults.pageTop
    val DashboardItemGapMiuix = defaults.dashboardItemGapMiuix
    val DashboardItemGapMaterial = defaults.dashboardItemGapMaterial
    val DashboardBottom = defaults.dashboardBottom
    val SettingsItemGap = defaults.settingsItemGap
    val SettingsBottom = defaults.settingsBottom
    val DetailItemGap = defaults.detailItemGap
    val DetailBottom = defaults.detailBottom
}
