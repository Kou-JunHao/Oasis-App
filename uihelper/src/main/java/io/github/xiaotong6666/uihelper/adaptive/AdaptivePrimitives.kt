/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.ExpanderItemSeparator
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonDefaults
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioCard
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.xiaotong6666.uihelper.fluent.FluentCardLayer
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.fluent.resolveFluentIcon
import io.github.xiaotong6666.uihelper.glasmio.GlasmioActivityIndicator
import io.github.xiaotong6666.uihelper.glasmio.GlasmioAdaptiveIcon
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.miuix.primitive.nativeVector
import io.github.xiaotong6666.uihelper.miuix.primitive.resolveMiuixIcon
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ExpandLess
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.composefluent.LocalContentAlpha as FluentLocalContentAlpha
import io.github.composefluent.LocalContentColor as FluentLocalContentColor
import io.github.composefluent.LocalTextStyle as FluentLocalTextStyle
import io.github.composefluent.component.AccentButton as FluentAccentButton
import io.github.composefluent.component.Button as FluentButton
import io.github.composefluent.component.ProgressBar as FluentProgressBar
import io.github.composefluent.component.ProgressRing as FluentProgressRing
import io.github.composefluent.component.SubtleButton as FluentSubtleButton
import io.github.composefluent.icons.Icons as FluentIcons
import io.github.composefluent.icons.regular.ChevronDown as FluentChevronDown
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator as MiuixInfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.basic.VerticalDivider as MiuixVerticalDivider

/**
 * Small escape hatch for genuinely app-specific structural differences.
 *
 * Prefer a semantic adaptive component whenever both skins represent the same UI concept.
 */
@Composable
fun AdaptiveContent(
    material: @Composable () -> Unit,
    miuix: @Composable () -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> material()
        UiMode.Miuix -> miuix()
    }
}

/** Explicit third-skin override; the two-slot overload retains its Material fallback. */
@Composable
fun AdaptiveContent(
    material: @Composable () -> Unit,
    miuix: @Composable () -> Unit,
    glasmio: @Composable () -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Material, UiMode.Fluent -> material()
        UiMode.Miuix -> miuix()
        UiMode.Glasmio -> glasmio()
    }
}

/** Explicit fourth-skin override including Fluent. */
@Composable
fun AdaptiveContent(
    material: @Composable () -> Unit,
    miuix: @Composable () -> Unit,
    glasmio: @Composable () -> Unit,
    fluent: @Composable () -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> material()
        UiMode.Miuix -> miuix()
        UiMode.Glasmio -> glasmio()
        UiMode.Fluent -> fluent()
    }
}

/** Native text widget without inserting extra wrap opportunities. */
@Composable
fun AdaptiveText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle,
    color: Color,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
) {
    when (LocalUiMode.current) {
        UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            softWrap = softWrap,
        )

        UiMode.Miuix -> MiuixText(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            softWrap = softWrap,
        )
    }
}

@Composable
@ReadOnlyComposable
fun <T> adaptiveValue(material: T, miuix: T): T = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> material
    UiMode.Miuix -> miuix
}

@Composable
@ReadOnlyComposable
fun <T> adaptiveValue(material: T, miuix: T, glasmio: T): T = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent -> material
    UiMode.Miuix -> miuix
    UiMode.Glasmio -> glasmio
}

@Composable
@ReadOnlyComposable
fun <T> adaptiveValue(material: T, miuix: T, glasmio: T, fluent: T): T = when (LocalUiMode.current) {
    UiMode.Material -> material
    UiMode.Miuix -> miuix
    UiMode.Glasmio -> glasmio
    UiMode.Fluent -> fluent
}

@Composable
@ReadOnlyComposable
fun adaptivePrimaryColor(): Color = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> MaterialTheme.colorScheme.primary
    UiMode.Miuix -> MiuixTheme.colorScheme.primary
}

@Composable
@ReadOnlyComposable
fun adaptiveErrorColor(): Color = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> MaterialTheme.colorScheme.error
    UiMode.Miuix -> MiuixTheme.colorScheme.error
}

@Composable
@ReadOnlyComposable
fun adaptiveOnSurfaceColor(): Color = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> MaterialTheme.colorScheme.onSurface
    UiMode.Miuix -> MiuixTheme.colorScheme.onSurface
}

@Composable
@ReadOnlyComposable
fun adaptiveSecondaryTextColor(): Color = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> MaterialTheme.colorScheme.onSurfaceVariant
    UiMode.Miuix -> MiuixTheme.colorScheme.onSurfaceVariantSummary
}

@Composable
@ReadOnlyComposable
fun adaptiveActionContentColor(): Color = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> MaterialTheme.colorScheme.onSurfaceVariant
    UiMode.Miuix -> MiuixTheme.colorScheme.onSurfaceVariantActions
}

@Composable
@ReadOnlyComposable
fun adaptiveContainerContentColor(): Color = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> MaterialTheme.colorScheme.onSurface
    UiMode.Miuix -> MiuixTheme.colorScheme.onSurfaceContainer
}

@Composable
fun AdaptiveIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent { GlasmioAdaptiveIcon(imageVector, contentDescription, modifier, tint) }
        UiMode.Fluent -> Icon(resolveFluentIcon(imageVector), contentDescription, modifier, tint)
        UiMode.Material -> Icon(imageVector, contentDescription, modifier, tint)
        UiMode.Miuix -> MiuixIcon(resolveMiuixIcon(imageVector), contentDescription, modifier, tint)
    }
}

@Composable
fun AdaptiveIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    // MIUIX and Material both ultimately consume a Compose Painter. Keeping the dispatch here
    // prevents feature code from depending on the concrete icon widget family.
    when (LocalUiMode.current) {
        UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> Icon(painter, contentDescription, modifier, tint)
        UiMode.Miuix -> MiuixIcon(painter, contentDescription, modifier, tint)
    }
}

/** Match Fluent Text and Icon defaults when a native button hosts Material-based slots. */
@Composable
private fun ProvideFluentButtonLocals(content: @Composable () -> Unit) {
    val textStyle = FluentLocalTextStyle.current
    CompositionLocalProvider(
        LocalContentColor provides FluentLocalContentColor.current.copy(alpha = FluentLocalContentAlpha.current),
        LocalTextStyle provides if (textStyle == TextStyle.Default) LocalTextStyle.current else textStyle,
        content = content,
    )
}

@Composable
fun AdaptiveFilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    materialContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    materialContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    miuixContainerColor: Color = MiuixTheme.colorScheme.surfaceContainerHigh,
    miuixContentColor: Color = MiuixTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent {
            GlasmioIconButton(onClick = onClick, modifier = modifier) { content() }
        }

        UiMode.Fluent -> FluentContent {
            FluentSubtleButton(onClick = onClick, modifier = modifier, iconOnly = true) {
                ProvideFluentButtonLocals(content)
            }
        }

        UiMode.Material -> FilledIconButton(
            onClick = onClick,
            modifier = modifier,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = materialContainerColor,
                contentColor = materialContentColor,
            ),
            content = content,
        )

        UiMode.Miuix -> MiuixIconButton(
            onClick = onClick,
            modifier = modifier,
            backgroundColor = miuixContainerColor,
        ) {
            CompositionLocalProvider(LocalContentColor provides miuixContentColor) { content() }
        }
    }
}

@Composable
fun AdaptiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    prominent: Boolean = false,
    materialColors: ButtonColors = ButtonDefaults.buttonColors(),
    materialContentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    AdaptiveButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        prominent = prominent,
        fluentSubtle = true,
        materialColors = materialColors,
        materialContentPadding = materialContentPadding,
        content = content,
    )
}

@Composable
fun AdaptiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    prominent: Boolean = false,
    fluentSubtle: Boolean,
    materialColors: ButtonColors = ButtonDefaults.buttonColors(),
    materialContentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent {
            GlasmioButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                emphasis = if (prominent) GlassEmphasis.Prominent else GlassEmphasis.Regular,
                size = GlasmioButtonSize.Large,
                content = content,
            )
        }

        UiMode.Fluent -> FluentContent {
            val fluentContent: @Composable RowScope.() -> Unit = {
                ProvideFluentButtonLocals { content() }
            }
            if (prominent) {
                FluentAccentButton(
                    onClick = onClick,
                    modifier = modifier,
                    disabled = !enabled,
                    content = fluentContent,
                )
            } else if (fluentSubtle) {
                FluentSubtleButton(
                    onClick = onClick,
                    modifier = modifier,
                    disabled = !enabled,
                    content = fluentContent,
                )
            } else {
                FluentButton(
                    onClick = onClick,
                    modifier = modifier,
                    disabled = !enabled,
                    content = fluentContent,
                )
            }
        }

        UiMode.Material -> Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = materialColors,
            contentPadding = materialContentPadding,
            content = content,
        )

        UiMode.Miuix -> {
            val colors = if (prominent) {
                MiuixButtonDefaults.buttonColorsPrimary()
            } else {
                MiuixButtonDefaults.buttonColors()
            }
            MiuixButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = colors,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides if (enabled) colors.contentColor else colors.disabledContentColor,
                ) {
                    content()
                }
            }
        }
    }
}

// Mirrors the Large button's text metrics for fit decisions only (GlassButtons.kt).
// The native button still provides the actual typography and glass interaction.
@Composable
private fun glasmioActionLabelStyle(): TextStyle = MaterialTheme.typography.labelLarge.copy(
    fontSize = 17.sp,
    lineHeight = 18.sp,
    letterSpacing = GlasmioTheme.letterSpacing(0.sp),
    fontWeight = FontWeight(510),
)

private val GlassActionHorizontalChrome = 62.dp // 2 * 20 padding + 18 icon + 4 native gap
private val CardActionContentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
private val CardActionIconSize = 18.dp
private val CardActionIconSpacing = 8.dp

@Composable
private fun cardActionLabelStyle(): TextStyle = when (LocalUiMode.current) {
    UiMode.Miuix -> MiuixTheme.textStyles.button
    UiMode.Fluent -> FluentTheme.typography.body.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium)
    UiMode.Material, UiMode.Glasmio -> MaterialTheme.typography.labelLarge
}

/**
 * Keep a weighted action row when all localized labels fit. On narrow windows or large
 * fonts, give every action its own full-width line rather than truncating its meaning.
 */
@Composable
fun AdaptiveCardActionGroup(
    labels: List<String>,
    weights: List<Float>,
    modifier: Modifier = Modifier,
    spacing: Dp = 12.dp,
    labelStyle: TextStyle = cardActionLabelStyle(),
    content: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    require(labels.size == weights.size && weights.all { it.isFinite() && it > 0f })
    if (labels.isEmpty()) return
    val mode = LocalUiMode.current
    val group: @Composable () -> Unit = {
        val style = if (mode == UiMode.Glasmio) glasmioActionLabelStyle() else labelStyle
        val direction = LocalLayoutDirection.current
        val chrome = if (mode == UiMode.Glasmio) {
            GlassActionHorizontalChrome
        } else {
            val padding = if (mode == UiMode.Miuix) MiuixButtonDefaults.InsideMargin else CardActionContentPadding
            padding.calculateLeftPadding(direction) + padding.calculateRightPadding(direction) +
                CardActionIconSize + CardActionIconSpacing
        }
        AdaptiveCardActionGroup(
            measurements = labels.map { label -> CardActionMeasurement(label, style, extraWidth = chrome) },
            weights = weights,
            modifier = modifier,
            spacing = spacing,
        ) { index, actionModifier, _ -> content(index, actionModifier) }
    }
    if (mode == UiMode.Glasmio) GlasmioContent { group() } else group()
}

/** Preserve the native pill while allowing the host constraints to grow for wrapped text. */
@Composable
private fun GlasmioCardActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    prominent: Boolean,
) {
    GlasmioContent {
        BoxWithConstraints(modifier = modifier, propagateMinConstraints = true) {
            val density = LocalDensity.current
            val measurer = rememberTextMeasurer()
            val style = glasmioActionLabelStyle()
            val textWidth = with(density) {
                (maxWidth - GlassActionHorizontalChrome).roundToPx().coerceAtLeast(1)
            }
            val measured = measurer.measure(label, style = style, constraints = Constraints(maxWidth = textWidth))
            val height = with(density) { measured.size.height.toDp() } + 16.dp
            GlasmioButton(
                onClick = onClick,
                modifier = Modifier.heightIn(min = maxOf(GlasmioButtonDefaults.LargeHeight, height)),
                enabled = enabled,
                emphasis = if (prominent) GlassEmphasis.Prominent else GlassEmphasis.Regular,
                size = GlasmioButtonSize.Large,
            ) {
                AdaptiveIcon(icon, null, Modifier.size(18.dp))
                Text(label, modifier = Modifier.weight(1f, fill = false))
            }
        }
    }
}

/** Compact icon-and-label action with the native button treatment of each skin. */
@Composable
fun AdaptiveCardActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    prominent: Boolean = false,
    singleLineLabel: Boolean = false,
    labelStyle: TextStyle = cardActionLabelStyle(),
    materialColors: ButtonColors = ButtonDefaults.buttonColors(),
) {
    if (LocalUiMode.current == UiMode.Glasmio) {
        GlasmioCardActionButton(label, icon, onClick, modifier, enabled, prominent)
        return
    }
    val content: @Composable RowScope.() -> Unit = {
        AdaptiveIcon(icon, null, Modifier.size(CardActionIconSize))
        Spacer(Modifier.width(CardActionIconSpacing))
        val maxLines = if (singleLineLabel) 1 else Int.MAX_VALUE
        val overflow = if (singleLineLabel) TextOverflow.Ellipsis else TextOverflow.Clip
        WrapSafeText(label, modifier = Modifier.weight(1f, fill = false), style = labelStyle, maxLines = maxLines, overflow = overflow)
    }
    val padding = CardActionContentPadding
    if (LocalUiMode.current == UiMode.Material && !prominent) {
        FilledTonalButton(onClick = onClick, modifier = modifier, enabled = enabled, contentPadding = padding, content = content)
    } else {
        AdaptiveButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            prominent = prominent,
            materialColors = materialColors,
            materialContentPadding = padding,
            content = content,
        )
    }
}

@Composable
fun AdaptiveTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent {
            GlasmioButton(onClick = onClick, modifier = modifier, enabled = enabled, size = GlasmioButtonSize.Large, content = content)
        }

        UiMode.Fluent -> FluentContent {
            FluentButton(
                onClick = onClick,
                modifier = modifier,
                disabled = !enabled,
            ) {
                ProvideFluentButtonLocals { content() }
            }
        }

        UiMode.Material -> FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = content,
        )

        UiMode.Miuix -> MiuixButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = MiuixButtonDefaults.buttonColorsPrimary(),
            content = content,
        )
    }
}

@Composable
fun AdaptiveTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    when (LocalUiMode.current) {
        UiMode.Fluent -> FluentContent {
            FluentSubtleButton(
                onClick = onClick,
                modifier = modifier,
                disabled = !enabled,
            ) {
                ProvideFluentButtonLocals { WrapSafeText(text = text) }
            }
        }

        UiMode.Material, UiMode.Glasmio -> TextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        ) {
            WrapSafeText(text = text)
        }

        UiMode.Miuix -> MiuixTextButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        )
    }
}

/**
 * Native card container with caller-owned visual tokens.
 * Project palettes stay in the project; widget-family selection stays here.
 */
@Composable
fun AdaptiveCardSurface(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    materialShape: Shape = MaterialTheme.shapes.large,
    materialContainerColor: Color = Color.Unspecified,
    miuixCornerRadius: Dp? = null,
    miuixContainerColor: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent {
            GlasmioCard(modifier = modifier) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        }

        UiMode.Fluent -> FluentContent {
            FluentCardLayer(modifier = modifier) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        }

        UiMode.Material -> {
            val colors = if (materialContainerColor == Color.Unspecified) {
                CardDefaults.cardColors()
            } else {
                CardDefaults.cardColors(containerColor = materialContainerColor)
            }
            Card(modifier = modifier, shape = materialShape, colors = colors) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        }

        UiMode.Miuix -> {
            val colors = if (miuixContainerColor == Color.Unspecified) {
                MiuixCardDefaults.defaultColors()
            } else {
                MiuixCardDefaults.defaultColors(color = miuixContainerColor)
            }
            if (miuixCornerRadius == null) {
                MiuixCard(
                    modifier = modifier,
                    insideMargin = PaddingValues(0.dp),
                    colors = colors,
                ) {
                    Column(modifier = Modifier.padding(contentPadding), content = content)
                }
            } else {
                MiuixCard(
                    modifier = modifier,
                    cornerRadius = miuixCornerRadius,
                    insideMargin = PaddingValues(0.dp),
                    colors = colors,
                ) {
                    Column(modifier = Modifier.padding(contentPadding), content = content)
                }
            }
        }
    }
}

@Composable
fun Modifier.adaptiveSurfaceBackground(
    materialColor: Color,
    materialShape: Shape,
    miuixColor: Color,
    miuixCornerRadius: Dp,
): Modifier = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> background(materialColor, materialShape)
    UiMode.Miuix -> squircleBackground(miuixColor, miuixCornerRadius)
}

@Composable
fun Modifier.adaptiveSurfaceClip(
    materialShape: Shape,
    miuixCornerRadius: Dp,
): Modifier = when (LocalUiMode.current) {
    UiMode.Material, UiMode.Fluent, UiMode.Glasmio -> clip(materialShape)
    UiMode.Miuix -> squircleClip(miuixCornerRadius)
}

@Composable
fun AdaptiveHorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = Dp.Hairline,
    materialThickness: Dp = thickness,
    miuixThickness: Dp = thickness,
    materialColor: Color = Color.Unspecified,
    miuixColor: Color = Color.Unspecified,
) {
    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent {
            HorizontalDivider(modifier = modifier, thickness = thickness, color = LocalGlassColors.current.separator)
        }

        UiMode.Fluent -> FluentContent {
            ExpanderItemSeparator(modifier = modifier)
        }

        UiMode.Material -> if (materialColor == Color.Unspecified) {
            HorizontalDivider(modifier = modifier, thickness = materialThickness)
        } else {
            HorizontalDivider(modifier = modifier, thickness = materialThickness, color = materialColor)
        }

        UiMode.Miuix -> if (miuixColor == Color.Unspecified) {
            MiuixHorizontalDivider(modifier = modifier, thickness = miuixThickness)
        } else {
            MiuixHorizontalDivider(modifier = modifier, thickness = miuixThickness, color = miuixColor)
        }
    }
}

@Composable
fun AdaptiveVerticalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = Dp.Hairline,
    materialColor: Color = Color.Unspecified,
    miuixColor: Color = Color.Unspecified,
) {
    when (LocalUiMode.current) {
        UiMode.Fluent -> FluentContent {
            // The vertical counterpart to the native 1.dp ExpanderItemSeparator.
            VerticalDivider(modifier = modifier, thickness = 1.dp, color = FluentTheme.colors.stroke.divider.default)
        }

        UiMode.Material, UiMode.Glasmio -> if (materialColor == Color.Unspecified) {
            VerticalDivider(modifier = modifier, thickness = thickness)
        } else {
            VerticalDivider(modifier = modifier, thickness = thickness, color = materialColor)
        }

        UiMode.Miuix -> if (miuixColor == Color.Unspecified) {
            MiuixVerticalDivider(modifier = modifier, thickness = thickness)
        } else {
            MiuixVerticalDivider(modifier = modifier, thickness = thickness, color = miuixColor)
        }
    }
}

@Composable
fun AdaptiveCircularProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    materialSize: Dp = size,
    miuixSize: Dp = size,
    materialStrokeWidth: Dp = 2.5.dp,
) {
    when (LocalUiMode.current) {
        UiMode.Fluent -> FluentContent {
            FluentProgressRing(modifier = modifier, size = size)
        }

        UiMode.Material, UiMode.Glasmio -> CircularProgressIndicator(
            modifier = modifier.size(materialSize),
            strokeWidth = materialStrokeWidth,
        )

        UiMode.Miuix -> MiuixCircularProgressIndicator(modifier = modifier, size = miuixSize)
    }
}

/** Material circular spinner paired with MIUIX's orbiting-dot progress indicator. */
@Composable
fun AdaptiveLinearProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val clamped = progress.coerceIn(0f, 1f)
    when (LocalUiMode.current) {
        UiMode.Fluent -> FluentContent {
            FluentProgressBar(
                progress = clamped,
                modifier = modifier,
            )
        }

        UiMode.Material, UiMode.Glasmio -> LinearProgressIndicator(
            progress = { clamped },
            modifier = modifier,
        )

        UiMode.Miuix -> MiuixLinearProgressIndicator(
            progress = clamped,
            modifier = modifier,
        )
    }
}

@Composable
fun AdaptiveInfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    materialStrokeWidth: Dp = 2.5.dp,
) {
    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioActivityIndicator(modifier = modifier, size = size)

        UiMode.Fluent -> FluentContent {
            FluentProgressRing(modifier = modifier, size = size)
        }

        UiMode.Material -> CircularProgressIndicator(
            modifier = modifier.size(size),
            strokeWidth = materialStrokeWidth,
        )

        UiMode.Miuix -> MiuixInfiniteProgressIndicator(modifier = modifier, size = size)
    }
}

/** Native expand affordance with skin-appropriate motion. */
@Composable
fun AdaptiveExpandIcon(
    expanded: Boolean,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    materialTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    materialSize: Dp = 24.dp,
    materialAnimationSpec: FiniteAnimationSpec<Float> = tween(durationMillis = 180),
    miuixTint: Color = MiuixTheme.colorScheme.onSurfaceVariantActions,
    miuixSize: Dp = 20.dp,
) {
    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent {
            val rotation = animateFloatAsState(
                targetValue = if (expanded) 180f else 0f,
                animationSpec = materialAnimationSpec,
                label = "GlasmioExpandIcon",
            )
            SfIcon(
                "chevron.down",
                contentDescription,
                modifier = modifier.rotate(rotation.value),
                size = 18.dp,
                tint = LocalGlassColors.current.tertiaryContent,
            )
        }

        UiMode.Fluent -> FluentContent {
            val rotation = animateFloatAsState(
                targetValue = if (expanded) 180f else 0f,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = 420f,
                ),
                label = "FluentExpandIcon",
            )
            Icon(
                imageVector = FluentIcons.Regular.FluentChevronDown,
                contentDescription = contentDescription,
                modifier = modifier.size(16.dp).rotate(rotation.value),
                tint = FluentTheme.colors.text.text.secondary,
            )
        }

        UiMode.Material -> {
            val rotation = animateFloatAsState(
                targetValue = if (expanded) 180f else 0f,
                animationSpec = materialAnimationSpec,
                label = "AdaptiveExpandIcon",
            )
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = contentDescription,
                modifier = modifier.size(materialSize).rotate(rotation.value),
                tint = materialTint,
            )
        }

        UiMode.Miuix -> {
            val progress = animateFloatAsState(
                targetValue = if (expanded) 1f else 0f,
                animationSpec = tween(durationMillis = 240),
                label = "MiuixExpandIcon",
            )
            val glyphBlend = ((progress.value - 0.38f) / 0.24f).coerceIn(0f, 1f)
            val rotation = progress.value * 180f

            Box(modifier = modifier.size(miuixSize)) {
                MiuixIcon(
                    imageVector = MiuixIcons.Symbol.ExpandMore1.nativeVector,
                    contentDescription = if (expanded) null else contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = rotation
                            alpha = 1f - glyphBlend
                        },
                    tint = miuixTint,
                )
                MiuixIcon(
                    imageVector = MiuixIcons.Symbol.ExpandLess.nativeVector,
                    contentDescription = if (expanded) contentDescription else null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = rotation
                            alpha = glyphBlend
                        },
                    tint = miuixTint,
                )
            }
        }
    }
}
