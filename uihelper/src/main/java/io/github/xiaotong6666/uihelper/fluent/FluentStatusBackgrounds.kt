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

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.composefluent.FluentTheme

/** Fluent InfoBar background roles for custom status surfaces under the active Fluent theme. */
object FluentStatusBackgrounds {
    val critical: Color
        @Composable get() = FluentTheme.colors.system.criticalBackground

    val caution: Color
        @Composable get() = FluentTheme.colors.system.cautionBackground

    val success: Color
        @Composable get() = FluentTheme.colors.system.successBackground

    val neutral: Color
        @Composable get() = FluentTheme.colors.system.neutralBackground

    val attention: Color
        @Composable get() = FluentTheme.colors.system.attentionBackground
}

/** Fluent system foregrounds paired with the status backgrounds above. */
object FluentStatusForegrounds {
    val critical: Color
        @Composable get() = FluentTheme.colors.system.critical

    val caution: Color
        @Composable get() = FluentTheme.colors.system.caution

    val success: Color
        @Composable get() = FluentTheme.colors.system.success

    val neutral: Color
        @Composable get() = FluentTheme.colors.system.neutral
}
