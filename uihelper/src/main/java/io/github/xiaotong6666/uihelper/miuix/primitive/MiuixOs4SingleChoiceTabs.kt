/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.miuix.primitive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4Active
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Native glass tabs over a flat, opaque [substrateColor] supplied by the surrounding surface.
 * When the native fixed slots cannot fit, the classic MIUIX row keeps every label scrollable.
 * [fallbackModifier] applies only to that classic row, independently of the shared [modifier].
 * [glassHorizontalInset] shrinks as needed to keep the native labels fully visible.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun MiuixOs4SingleChoiceTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    substrateColor: Color,
    modifier: Modifier = Modifier,
    fallbackModifier: Modifier = Modifier,
    glassHorizontalInset: Dp = 0.dp,
) {
    if (labels.isEmpty()) return
    if (!isMiuixOs4Active() || selectedIndex !in labels.indices || substrateColor.alpha != 1f) {
        MiuixHorizontalSingleChoiceTabs(labels, selectedIndex, onSelectedIndexChange, modifier.then(fallbackModifier))
        return
    }

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val textStyles = MiuixTheme.textStyles
        val measurer = rememberTextMeasurer(cacheSize = labels.size * 2)
        val bounds = labels.flatMap { label ->
            listOf(textStyles.subtitle, textStyles.body2).map { style ->
                measurer.measure(label, style = style, softWrap = false, maxLines = 1).size
            }
        }
        val defaults = GlassSegmentedTabRowDefaults
        val insetPx = with(density) {
            if (!constraints.hasBoundedWidth) {
                null
            } else {
                glassSegmentedTabsInset(
                    available = IntSize(constraints.maxWidth, minOf(constraints.maxHeight, defaults.Height.roundToPx())),
                    label = IntSize(bounds.maxOf { it.width }, bounds.maxOf { it.height }),
                    count = labels.size,
                    trackPaddingPx = defaults.TrackPadding.roundToPx(),
                    tabGapPx = defaults.TabGap.roundToPx(),
                    labelPaddingPx = defaults.TabPaddingHorizontal.roundToPx(),
                    requestedInsetPx = glassHorizontalInset.roundToPx(),
                )
            }
        }
        if (insetPx == null) {
            MiuixHorizontalSingleChoiceTabs(labels, selectedIndex, onSelectedIndexChange, fallbackModifier)
        } else {
            // Capture the actual flat surface beneath the track, never the tabs themselves.
            val substrate = rememberLayerBackdrop(backgroundColor = substrateColor)
            Box(Modifier.padding(horizontal = with(density) { insetPx.toDp() })) {
                Box(Modifier.matchParentSize().layerBackdrop(substrate))
                GlassSegmentedTabRow(
                    tabs = labels,
                    selectedIndex = selectedIndex,
                    onSelect = { index ->
                        if (index != selectedIndex) onSelectedIndexChange(index)
                    },
                    backdrop = substrate,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

internal fun glassSegmentedTabsInset(
    available: IntSize,
    label: IntSize,
    count: Int,
    trackPaddingPx: Int,
    tabGapPx: Int,
    labelPaddingPx: Int,
    requestedInsetPx: Int = 0,
): Int? {
    val requiredWidth = (label.width + 2 * labelPaddingPx) * count +
        tabGapPx * (count - 1) + 2 * trackPaddingPx
    val requiredHeight = label.height + 2 * trackPaddingPx
    val spareWidth = available.width - requiredWidth
    return if (count > 0 && spareWidth >= 0 && available.height >= requiredHeight) {
        requestedInsetPx.coerceIn(0, spareWidth / 2)
    } else {
        null
    }
}
