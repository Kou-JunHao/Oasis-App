/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.glasmio

import androidx.compose.animation.core.Transition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.IosTextStyle
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.ui.glasmioGroupedListSeparator
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveExpandIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveHorizontalDivider
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.insetSectionColors

/** Two vertically stacked label/value rows; can be placed alongside other tiles. */
@Composable
fun GlasmioFactPair(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlasmioInsetSurface(
        modifier = modifier.fillMaxHeight(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        first()
        val colors = LocalGlassColors.current
        if (colors.isDark) {
            AdaptiveHorizontalDivider()
        } else {
            Spacer(
                Modifier.fillMaxWidth().height(1.dp)
                    .glasmioGroupedListSeparator(colors.insetSectionColors().separator),
            )
        }
        second()
    }
}

@Composable
fun GlasmioFactLine(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = Color.Unspecified,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        if (icon != null) {
            Box(Modifier.padding(top = 2.dp).size(13.dp), contentAlignment = Alignment.Center) {
                AdaptiveIcon(icon, null, Modifier.size(13.dp), tint = iconTint)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            GlasmioContentText(label, IosTextStyle.Footnote)
            GlasmioContentText(value, IosTextStyle.Body)
        }
    }
}

/** A compact highlighted item, with an optional caller-provided accessory below its detail. */
@Composable
fun GlasmioHighlightRow(
    title: String,
    detail: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    accessory: (@Composable () -> Unit)? = null,
) {
    GlasmioInsetSurface(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AdaptiveIcon(icon, null, Modifier.size(18.dp), tint = iconTint)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GlasmioContentText(title, IosTextStyle.Headline)
                GlasmioContentText(detail, IosTextStyle.Subheadline)
                accessory?.invoke()
            }
        }
    }
}

/** Status presentation; meaning, labels and severity color are supplied by the host. */
@Composable
fun GlasmioStatusSummary(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) {
    Column(modifier.widthIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AdaptiveIcon(icon, null, Modifier.size(18.dp), tint = tint)
            GlasmioContentText(label, IosTextStyle.Headline, color = tint)
        }
        supportingText?.let { GlasmioContentText(it, IosTextStyle.Caption1) }
    }
}

/** A native expandable list header with an optional small badge on the leading glyph. */
@Composable
fun GlasmioExpandableCardHeader(
    title: String,
    subtitle: String?,
    transition: Transition<Boolean>,
    expanded: Boolean,
    onToggle: () -> Unit,
    toggleDescription: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    badgeIcon: ImageVector? = null,
    badgeTint: Color = Color.Unspecified,
    badgeContentDescription: String? = null,
    accessory: (@Composable () -> Unit)? = null,
) {
    GlasmioCardRow(
        title = title,
        subtitle = subtitle,
        subtitleVisible = !expanded,
        expansionTransition = transition,
        modifier = modifier.semantics { onClick(label = toggleDescription, action = null) },
        onClick = onToggle,
        leading = {
            Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                AdaptiveIcon(icon, null, Modifier.size(24.dp), tint = iconTint)
                if (badgeIcon != null) {
                    AdaptiveIcon(
                        badgeIcon,
                        badgeContentDescription,
                        Modifier.align(Alignment.BottomEnd).size(12.dp),
                        tint = badgeTint,
                    )
                }
            }
        },
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                accessory?.invoke()
                AdaptiveExpandIcon(expanded = expanded)
            }
        },
    )
}
