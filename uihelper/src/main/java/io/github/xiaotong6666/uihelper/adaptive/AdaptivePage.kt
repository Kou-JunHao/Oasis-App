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

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.chrome.AdaptiveGlasmioLargeTitle
import io.github.xiaotong6666.uihelper.chrome.BindAdaptivePageScroll
import io.github.xiaotong6666.uihelper.chrome.hasAdaptiveGlasmioLargeTitle
import io.github.xiaotong6666.uihelper.mode.LocalContentSpacingConfig
import io.github.xiaotong6666.uihelper.mode.LocalInteractionConfig
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

@Composable
fun Modifier.adaptiveVerticalScrollFeedback(): Modifier = when (LocalUiMode.current) {
    UiMode.Miuix -> {
        val config = LocalInteractionConfig.current
        this.then(if (config.hapticFeedbackEnabled) Modifier.scrollEndHaptic() else Modifier)
            .then(if (config.overscrollEnabled) Modifier.overScrollVertical() else Modifier)
    }

    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> this
}

@Composable
fun Modifier.adaptiveViewportOverscroll(materialEffect: OverscrollEffect?): Modifier = when (LocalUiMode.current) {
    UiMode.Miuix -> this
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> if (materialEffect != null && LocalInteractionConfig.current.overscrollEnabled) this.overscroll(materialEffect) else this
}

@Composable
fun adaptiveScrollableOverscrollEffect(materialEffect: OverscrollEffect?): OverscrollEffect? = when (LocalUiMode.current) {
    UiMode.Miuix -> null
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> materialEffect.takeIf { LocalInteractionConfig.current.overscrollEnabled }
}

@Composable
fun AdaptiveScrollColumn(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 16.dp,
    verticalSpacing: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    val scrollFeedbackModifier = Modifier.adaptiveVerticalScrollFeedback()
    if (LocalUiMode.current == UiMode.Glasmio) {
        BindAdaptivePageScroll(scrollState)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(scrollFeedbackModifier)
            .then(modifier)
            .verticalScroll(scrollState)
            .padding(contentPadding)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
    ) {
        if (LocalUiMode.current == UiMode.Glasmio && hasAdaptiveGlasmioLargeTitle()) {
            AdaptiveGlasmioLargeTitle()
        }
        content()
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = LocalContentSpacingConfig.current
    val horizontalPadding = when (LocalUiMode.current) {
        UiMode.Miuix -> spacing.miuixHorizontal
        UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> spacing.materialHorizontal
    }

    Column {
        SettingsGroupHeader(title)
        if (LocalUiMode.current == UiMode.Material) {
            // NativeSettingsSegmentedGroup already renders M3 expressive segmented rows; wrapping
            // them in SettingsGroupMaterial's tonal card would hide the 2dp gaps between rows.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding),
                content = content,
            )
        } else {
            Box(modifier = Modifier.padding(horizontal = horizontalPadding)) {
                SettingsGroup(content)
            }
        }
    }
}
