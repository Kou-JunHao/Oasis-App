/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.glasmio

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import io.github.neoruaa.glasmio.glass.LocalBlurBackdrop
import io.github.neoruaa.glasmio.glass.glassBackdropSource
import io.github.neoruaa.glasmio.glass.render.backdrops.LayerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.glass.trackBackdropPosition
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode

internal val LocalGlasmioNavigationBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/**
 * A second page recording reserved for separate-window dialogs and sheets.
 * Inline glass controls keep their own source; they must not sample this recording.
 */
@Composable
fun AdaptiveBackdropHost(content: @Composable () -> Unit) {
    AdaptiveBackdropHost(reuseNavigationBackdrop = false, navigationSourceActive = false, content = content)
}

/** Reuse the navigation scaffold recording for root-level modal consumers when it is active. */
@Composable
fun AdaptiveBackdropHost(
    reuseNavigationBackdrop: Boolean,
    navigationSourceActive: Boolean,
    content: @Composable () -> Unit,
) {
    val glasmio = LocalUiMode.current == UiMode.Glasmio
    val navigationBackdrop = if (glasmio && reuseNavigationBackdrop) rememberLayerBackdrop() else null
    val capture = glasmio && (!reuseNavigationBackdrop || !navigationSourceActive)
    val captureBackdrop = if (capture) rememberLayerBackdrop() else null
    val backdrop = captureBackdrop ?: navigationBackdrop
    val locals = if (backdrop != null) arrayOf(LocalBlurBackdrop provides backdrop) else emptyArray()
    CompositionLocalProvider(LocalGlasmioNavigationBackdrop provides navigationBackdrop, *locals) {
        Box(
            modifier = Modifier.fillMaxSize().then(
                if (captureBackdrop != null) {
                    Modifier.glassBackdropSource(captureBackdrop).trackBackdropPosition(captureBackdrop)
                } else {
                    Modifier
                },
            ),
            propagateMinConstraints = true,
        ) { content() }
    }
}
