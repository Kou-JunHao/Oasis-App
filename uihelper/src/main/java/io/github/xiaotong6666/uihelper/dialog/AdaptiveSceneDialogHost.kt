/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

package io.github.xiaotong6666.uihelper.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.xiaotong6666.uihelper.miuix.effect.rememberMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4ChromeActive
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop

internal class MiuixSceneDialogHost(val backdrop: LayerBackdrop?)

internal val LocalMiuixSceneDialogHost = staticCompositionLocalOf<MiuixSceneDialogHost?> { null }

/**
 * Presents whole-scene dialogs above destination Scaffolds. A glass renderer reads only the
 * lower scene, never its own scrim or contents. Keep [active] true through native exit.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AdaptiveSceneDialogHost(
    active: Boolean,
    content: @Composable () -> Unit,
    dialogs: @Composable () -> Unit,
) {
    val glass = isMiuixOs4ChromeActive()
    val backdrop = rememberMiuixBlurBackdrop(enabled = glass && active)
    Box(Modifier.fillMaxSize(), propagateMinConstraints = true) {
        Box(
            modifier = backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier,
            propagateMinConstraints = true,
        ) {
            content()
        }
        if (glass) {
            if (active) {
                Scaffold(
                    modifier = Modifier.matchParentSize(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                ) {
                    CompositionLocalProvider(LocalMiuixSceneDialogHost provides MiuixSceneDialogHost(backdrop)) {
                        dialogs()
                    }
                }
            }
        } else {
            dialogs()
        }
    }
}
