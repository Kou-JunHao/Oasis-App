/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.glasmio

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.luminance
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.LocalGlasmioDisplayCutoutFixEnabled
import io.github.neoruaa.glasmio.glass.LocalBlurBackdrop
import io.github.neoruaa.glasmio.glass.LocalGlassBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberCanvasBackdrop
import io.github.xiaotong6666.uihelper.mode.LocalGlasmioConfig

private val LocalGlasmioThemeInstalled = staticCompositionLocalOf { false }

/**
 * Installs native Glasmio tokens once for a subtree. Inline controls without a page
 * source sample their own uniform surface; a surrounding scaffold can provide a real
 * backdrop for its overlays. Never replace an existing backdrop with an empty one.
 */
@Composable
fun GlasmioContent(content: @Composable () -> Unit) {
    check(Build.VERSION.SDK_INT >= 31) { "Glasmio requires Android 12" }
    if (LocalGlasmioThemeInstalled.current) {
        content()
        return
    }
    val scheme = MaterialTheme.colorScheme
    val surface = rememberCanvasBackdrop(scheme.surface)
    CompositionLocalProvider(
        LocalGlasmioThemeInstalled provides true,
        LocalGlasmioDisplayCutoutFixEnabled provides false,
        LocalGlassBackdrop providesDefault surface,
        LocalBlurBackdrop providesDefault surface,
    ) {
        GlasmioTheme(
            isDark = scheme.background.luminance() < 0.5f,
            colorScheme = scheme,
            typography = MaterialTheme.typography,
            appearance = LocalGlasmioConfig.current.appearance,
            content = content,
        )
    }
}
