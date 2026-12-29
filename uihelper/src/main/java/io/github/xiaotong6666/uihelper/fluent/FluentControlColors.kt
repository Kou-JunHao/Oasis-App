/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License").
 */

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.composefluent.FluentTheme

/** Native token roles for app-owned Fluent control slots. */
object FluentControlColors {
    val subtleHighlight: Color
        @Composable get() = FluentTheme.colors.subtleFill.secondary

    val subtlePressed: Color
        @Composable get() = FluentTheme.colors.subtleFill.tertiary

    val tertiaryText: Color
        @Composable get() = FluentTheme.colors.text.text.tertiary
}
