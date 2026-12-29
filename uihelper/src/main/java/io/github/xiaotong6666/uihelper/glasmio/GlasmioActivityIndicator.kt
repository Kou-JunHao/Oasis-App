/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.glasmio

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.icons.SfIcon

@Composable
fun GlasmioActivityIndicator(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    val transition = rememberInfiniteTransition(label = "Activity")
    val rotation = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "Rotation",
    )
    GlasmioContent {
        SfIcon(
            "progress.indicator",
            null,
            modifier = modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
                .graphicsLayer { rotationZ = rotation.value },
            tint = LocalGlassColors.current.secondaryContent,
            size = size,
        )
    }
}
