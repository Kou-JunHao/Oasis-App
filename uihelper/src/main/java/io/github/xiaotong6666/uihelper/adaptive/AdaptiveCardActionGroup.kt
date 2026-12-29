/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Width inputs for an action rendered by the caller's native component. */
data class CardActionMeasurement(
    val label: String,
    val textStyle: TextStyle,
    val contentPadding: PaddingValues = PaddingValues(0.dp),
    val minimumWidth: Dp = 0.dp,
    val extraWidth: Dp = 0.dp,
)

internal fun fitsCardActionRow(
    width: Dp,
    requiredWidths: List<Dp>,
    weights: List<Float>,
    spacing: Dp,
): Boolean {
    val available = width - spacing * (requiredWidths.size - 1)
    val totalWeight = weights.sum()
    return requiredWidths.indices.all { index ->
        requiredWidths[index] <= available * (weights[index] / totalWeight)
    }
}

/**
 * Chooses the layout using the actual text style, insets and minimum width of each action.
 * The caller keeps its button rendering and receives whether the actions are stacked.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AdaptiveCardActionGroup(
    measurements: List<CardActionMeasurement>,
    weights: List<Float>,
    modifier: Modifier = Modifier,
    spacing: Dp = 12.dp,
    stackedSpacing: Dp = spacing,
    reverseStacked: Boolean = false,
    content: @Composable (index: Int, modifier: Modifier, stacked: Boolean) -> Unit,
) {
    require(measurements.size == weights.size && weights.all { it.isFinite() && it > 0f })
    if (measurements.isEmpty()) return
    BoxWithConstraints(modifier = modifier) {
        val measurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val direction = LocalLayoutDirection.current
        val requiredWidths = measurements.map { measurement ->
            val layout = measurer.measure(
                measurement.label,
                style = measurement.textStyle,
                softWrap = false,
                maxLines = 1,
            )
            val labelWidth = with(density) { layout.size.width.toDp() }
            val padding = measurement.contentPadding
            maxOf(
                measurement.minimumWidth,
                labelWidth + padding.calculateLeftPadding(direction) + padding.calculateRightPadding(direction) +
                    measurement.extraWidth,
            )
        }
        if (fitsCardActionRow(maxWidth, requiredWidths, weights, spacing)) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing), verticalAlignment = Alignment.CenterVertically) {
                measurements.indices.forEach { index -> content(index, Modifier.weight(weights[index]), false) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(stackedSpacing)) {
                val order = if (reverseStacked) measurements.indices.reversed() else measurements.indices
                for (index in order) content(index, Modifier.fillMaxWidth(), true)
            }
        }
    }
}
