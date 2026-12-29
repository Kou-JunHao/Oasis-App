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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import io.github.xiaotong6666.uihelper.mode.LocalResponsiveConfig
import io.github.xiaotong6666.uihelper.mode.ResponsiveConfig

@Composable
fun shouldShowSplitPane(): Boolean {
    val windowInfo = LocalWindowInfo.current
    val density = LocalResources.current.displayMetrics.density
    val widthDp = windowInfo.containerSize.width / density
    val heightDp = windowInfo.containerSize.height / density
    return shouldUseNavigationRail(widthDp, heightDp, LocalResponsiveConfig.current)
}

/** Maintain the configured 840dp / landscape-600dp transition independent of UI font scaling. */
internal fun shouldUseNavigationRail(
    widthDp: Float,
    heightDp: Float,
    config: ResponsiveConfig = ResponsiveConfig(),
): Boolean = widthDp >= config.navigationRailWidth.value ||
    (widthDp >= config.landscapeNavigationRailWidth.value && widthDp > 0f && heightDp / widthDp < config.landscapeAspectRatio)
