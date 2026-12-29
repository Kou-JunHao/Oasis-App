/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.composefluent.FluentTheme
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.core.LocalGlassDimensions
import io.github.xiaotong6666.uihelper.fluent.FluentCardLayer
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** A decorative or accessible icon tile, with native theme defaults and optional overrides. */
@Composable
fun AdaptiveHeroGlyph(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    surfaceColor: Color = Color.Unspecified,
    shape: Shape? = null,
    containerSize: Dp = 80.dp,
    iconSize: Dp = containerSize / 2,
    contentDescription: String? = null,
    tint: Color = Color.Unspecified,
) {
    val content: @Composable (Color) -> Unit = { color ->
        AdaptiveIcon(icon, contentDescription, Modifier.size(iconSize), if (tint == Color.Unspecified) color else tint)
    }
    when (LocalUiMode.current) {
        UiMode.Miuix -> {
            val colors = MiuixTheme.colorScheme
            if (surfaceColor == Color.Unspecified && shape == null) {
                Card(modifier = modifier.size(containerSize), insideMargin = PaddingValues(0.dp)) {
                    Box(Modifier.size(containerSize), contentAlignment = Alignment.Center) { content(colors.onSurface) }
                }
            } else {
                Box(
                    modifier.size(containerSize).background(
                        if (surfaceColor == Color.Unspecified) colors.surfaceContainer else surfaceColor,
                        shape ?: RoundedCornerShape(CardDefaults.CornerRadius),
                    ),
                    contentAlignment = Alignment.Center,
                ) { content(colors.onSurface) }
            }
        }

        UiMode.Glasmio -> GlasmioContent {
            val colors = LocalGlassColors.current
            Box(
                modifier.size(containerSize).background(
                    if (surfaceColor == Color.Unspecified) colors.elevatedBackground else surfaceColor,
                    shape ?: ContinuousRoundedRectangle(LocalGlassDimensions.current.compactCornerRadius),
                ),
                contentAlignment = Alignment.Center,
            ) { content(colors.content) }
        }

        UiMode.Fluent -> FluentContent {
            val colors = FluentTheme.colors
            FluentCardLayer(
                modifier = modifier.size(containerSize),
                color = if (surfaceColor == Color.Unspecified) colors.background.card.default else surfaceColor,
                cornerRadius = 8.dp,
            ) {
                Box(Modifier.size(containerSize), contentAlignment = Alignment.Center) { content(colors.text.text.primary) }
            }
        }

        UiMode.Material -> Box(
            modifier.size(containerSize).background(
                if (surfaceColor == Color.Unspecified) MaterialTheme.colorScheme.surfaceContainer else surfaceColor,
                shape ?: MaterialTheme.shapes.large,
            ),
            contentAlignment = Alignment.Center,
        ) { content(MaterialTheme.colorScheme.onSurface) }
    }
}
