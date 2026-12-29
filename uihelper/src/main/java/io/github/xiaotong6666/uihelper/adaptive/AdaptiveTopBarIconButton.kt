/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4ChromeActive
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Opt into the native glass button when used in a MIUIX OS4 top bar's actions slot.
 * The button inherits that bar's material and has a native static fallback without a backdrop.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AdaptiveFilledIconButton(
    onClick: () -> Unit,
    miuixGlassTopBar: Boolean,
    modifier: Modifier = Modifier,
    materialContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    materialContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    miuixContainerColor: Color = MiuixTheme.colorScheme.surfaceContainerHigh,
    miuixContentColor: Color = MiuixTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    if (miuixGlassTopBar && isMiuixOs4ChromeActive()) {
        GlassIconButton(
            onClick = onClick,
            modifier = modifier.semantics { role = Role.Button },
        ) {
            CompositionLocalProvider(LocalContentColor provides miuixContentColor) { content() }
        }
        return
    }
    AdaptiveFilledIconButton(
        onClick = onClick,
        modifier = modifier,
        materialContainerColor = materialContainerColor,
        materialContentColor = materialContentColor,
        miuixContainerColor = miuixContainerColor,
        miuixContentColor = miuixContentColor,
        content = content,
    )
}
