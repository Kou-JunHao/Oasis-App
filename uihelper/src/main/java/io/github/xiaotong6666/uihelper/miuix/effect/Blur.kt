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

package io.github.xiaotong6666.uihelper.miuix.effect

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalWithComputedDefaultOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import io.github.xiaotong6666.uihelper.mode.LocalMiuixConfig
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.material.isRenderEffectSupported
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

val LocalMiuixBlurActive = staticCompositionLocalOf { false }
val LocalMiuixBlurEnabled = compositionLocalWithComputedDefaultOf { LocalMiuixConfig.currentValue.blurEnabled }
val LocalMiuixBlurBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

@Composable
fun rememberMiuixBlurBackdrop(enabled: Boolean = LocalMiuixBlurEnabled.current): LayerBackdrop? {
    // RenderEffect exists on API 31, but MIUIX's backdrop pipeline also needs
    // RuntimeShader (API 33). Never make chrome transparent without that effect.
    if (!enabled || !isRuntimeShaderSupported() || !isRenderEffectSupported()) return null
    val surface = MiuixTheme.colorScheme.surface
    return rememberLayerBackdrop(backgroundColor = surface)
}

@Composable
fun MiuixBlurredChrome(
    backdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.miuixChromeBlur(backdrop)) {
        content()
    }
}

@Composable
internal fun Modifier.miuixChromeBlur(backdrop: LayerBackdrop?): Modifier {
    if (backdrop == null) return this
    val config = LocalMiuixConfig.current
    return textureBlur(
        backdrop = backdrop,
        shape = RectangleShape,
        blurRadius = config.blurRadius,
        colors = BlurColors(
            blendColors = listOf(
                BlendColorEntry(color = MiuixTheme.colorScheme.surface.copy(alpha = config.blurSurfaceAlpha)),
            ),
        ),
    )
}

@Composable
fun miuixChromeColor(blurActive: Boolean): Color = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
