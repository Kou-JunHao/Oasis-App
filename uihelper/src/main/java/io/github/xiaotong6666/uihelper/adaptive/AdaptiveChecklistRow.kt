/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceEntry
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.composefluent.component.CheckBox as FluentCheckBox
import top.yukonga.miuix.kmp.basic.Text as MiuixText

/** A read-only status row. The host supplies state, localized accessibility text and any controls. */
@Composable
fun AdaptiveChecklistRow(
    icon: ImageVector,
    text: String,
    isComplete: Boolean,
    modifier: Modifier = Modifier,
    labelStyle: TextStyle? = null,
    completedLabelStyle: TextStyle? = null,
    completedIcon: ImageVector = Icons.Rounded.CheckCircle,
    iconSize: Dp = 22.dp,
    showTopSeparator: Boolean = false,
    statusDescription: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val iconScale by animateFloatAsState(
        targetValue = if (isComplete) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "checklist_icon_scale",
    )
    val rowModifier = if (statusDescription == null) {
        modifier
    } else {
        modifier.semantics {
            stateDescription = statusDescription
        }
    }
    val customStyle = if (isComplete) completedLabelStyle ?: labelStyle else labelStyle
    val glyph: @Composable (Color, Modifier) -> Unit = { color, glyphModifier ->
        AdaptiveIcon(
            imageVector = if (isComplete) completedIcon else icon,
            contentDescription = null,
            modifier = glyphModifier.size(iconSize).graphicsLayer {
                scaleX = iconScale
                scaleY = iconScale
            },
            tint = color,
        )
    }

    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent {
            val colors = LocalGlassColors.current
            val color = if (isComplete) colors.content else colors.secondaryContent
            GlasmioPreferenceEntry(
                modifier = rowModifier,
                title = {
                    Text(text, style = customStyle ?: IosTypography.body, color = color)
                },
                icon = { glyph(color, Modifier) },
                trailingContent = trailing,
                showTopSeparator = showTopSeparator,
            )
        }

        UiMode.Miuix -> Column(rowModifier.fillMaxWidth()) {
            if (showTopSeparator) {
                AdaptiveHorizontalDivider(Modifier.padding(start = 16.dp + iconSize + 12.dp, end = 16.dp))
            }
            val colors = MiuixTheme.colorScheme
            val color = if (isComplete) colors.onSurface else colors.onSurfaceVariantActions
            BasicComponent(
                startAction = { glyph(color, Modifier.padding(end = 12.dp)) },
                endActions = trailing?.let { content -> { content() } },
            ) {
                MiuixText(text, style = customStyle ?: MiuixTheme.textStyles.headline1, color = color)
            }
        }

        UiMode.Fluent -> FluentContent {
            val colors = FluentTheme.colors
            Column(rowModifier.fillMaxWidth()) {
                if (showTopSeparator) {
                    AdaptiveHorizontalDivider(Modifier.padding(start = 16.dp + iconSize + 12.dp, end = 16.dp))
                }
                val color = if (isComplete) colors.text.text.primary else colors.text.text.secondary
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FluentCheckBox(
                        checked = isComplete,
                        enabled = false,
                        onCheckStateChange = {},
                    )
                    Text(
                        text = text,
                        modifier = Modifier.weight(1f),
                        style = customStyle ?: FluentTheme.typography.body,
                        color = color,
                    )
                    trailing?.invoke()
                }
            }
        }

        UiMode.Material -> Column(rowModifier.fillMaxWidth()) {
            if (showTopSeparator) {
                AdaptiveHorizontalDivider(Modifier.padding(start = 16.dp + iconSize + 12.dp, end = 16.dp))
            }
            val color = if (isComplete) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                glyph(color, Modifier)
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    style = customStyle ?: MaterialTheme.typography.bodyMedium.let {
                        if (isComplete) it.copy(fontWeight = FontWeight.Medium) else it
                    },
                    color = color,
                )
                trailing?.invoke()
            }
        }
    }
}
