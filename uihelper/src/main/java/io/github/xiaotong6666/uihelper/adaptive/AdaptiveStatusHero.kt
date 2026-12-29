/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.composefluent.FluentTheme
import io.github.composefluent.background.BackgroundSizing
import io.github.composefluent.background.Layer
import io.github.composefluent.component.InfoBarDefaults
import io.github.composefluent.component.InfoBarSeverity
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.glasmio.GlasmioFeatureSurface
import io.github.xiaotong6666.uihelper.miuix.primitive.MiuixHeroIconMode
import io.github.xiaotong6666.uihelper.miuix.primitive.StatusHeroCardMiuix
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.composefluent.icons.Icons as FluentIcons
import io.github.composefluent.icons.regular.Info as FluentInfoRegular
import io.github.composefluent.icons.regular.ShieldCheckmark as FluentShieldCheckmarkRegular
import io.github.composefluent.icons.regular.ShieldError as FluentShieldErrorRegular
import io.github.composefluent.icons.regular.Warning as FluentWarningRegular

enum class StatusHeroTone {
    Danger,
    Warning,
    Success,
    Neutral,
}

/**
 * Status-first hero shared by utility apps. The app owns status semantics and slot content;
 * uihelper owns the native Material/MIUIX composition and tone mapping.
 */
@Composable
fun AdaptiveStatusHeroCard(
    title: String,
    summary: String,
    icon: ImageVector,
    tone: StatusHeroTone,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    materialContentColor: Color? = null,
    metaContent: (@Composable ColumnScope.(contentColor: Color) -> Unit)? = null,
    actionContent: (@Composable ColumnScope.(contentColor: Color) -> Unit)? = null,
    miuixHeroIconMode: MiuixHeroIconMode = MiuixHeroIconMode.Preserve,
    miuixMetaContentEndPadding: Dp = 108.dp,
    glasmioIcon: ImageVector = icon,
    glasmioActionContent: (@Composable ColumnScope.(contentColor: Color) -> Unit)? = actionContent,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> {
            val containerColor = when (tone) {
                StatusHeroTone.Danger -> MiuixTheme.colorScheme.errorContainer

                StatusHeroTone.Warning,
                StatusHeroTone.Success,
                -> lerp(MiuixTheme.colorScheme.surfaceContainer, accentColor, 0.15f)

                StatusHeroTone.Neutral -> MiuixTheme.colorScheme.surfaceContainerHighest
            }
            val resolvedAccent = if (tone == StatusHeroTone.Danger) MiuixTheme.colorScheme.error else accentColor
            val contentColor = MiuixTheme.colorScheme.onSurface
            StatusHeroCardMiuix(
                title = title,
                summary = summary,
                icon = icon,
                containerColor = containerColor,
                accentColor = resolvedAccent,
                modifier = modifier,
                onClick = onClick,
                metaContent = metaContent?.let { content -> { content(contentColor) } },
                actionContent = actionContent?.let { content -> { content(contentColor) } },
                iconMode = miuixHeroIconMode,
                metaContentEndPadding = miuixMetaContentEndPadding,
            )
        }

        UiMode.Glasmio -> {
            val contentColor = MaterialTheme.colorScheme.onSurface
            GlasmioFeatureSurface(modifier = modifier.fillMaxWidth(), onClick = onClick) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AdaptiveIcon(glasmioIcon, null, Modifier.size(30.dp), tint = accentColor)
                        WrapSafeText(title, style = MaterialTheme.typography.headlineSmall, color = contentColor)
                    }
                    WrapSafeText(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    metaContent?.invoke(this, contentColor)
                }
                glasmioActionContent?.let { action ->
                    AdaptiveHorizontalDivider()
                    action(contentColor)
                }
            }
        }

        UiMode.Fluent -> FluentContent {
            val colors = FluentTheme.colors
            val severity = when (tone) {
                StatusHeroTone.Danger -> InfoBarSeverity.Critical
                StatusHeroTone.Warning -> InfoBarSeverity.Warning
                StatusHeroTone.Success -> InfoBarSeverity.Success
                StatusHeroTone.Neutral -> InfoBarSeverity.Informational
            }
            val infoBarColors = InfoBarDefaults.colors(severity)
            val bgColor = if (tone == StatusHeroTone.Neutral) {
                MaterialTheme.colorScheme.surfaceContainer
            } else {
                infoBarColors.backgroundColor
            }
            val contentColor = infoBarColors.contentColor
            val secondaryColor = colors.text.text.secondary
            val interactionSource = remember { MutableInteractionSource() }
            val actionInteraction = remember { MutableInteractionSource() }
            val actionPressed by actionInteraction.collectIsPressedAsState()
            Layer(
                modifier = modifier
                    .fillMaxWidth()
                    .then(
                        if (onClick != null && actionContent == null) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = onClick,
                            )
                        } else {
                            Modifier
                        },
                    ),
                shape = FluentTheme.shapes.overlay,
                color = bgColor,
                border = BorderStroke(1.dp, colors.stroke.card.default),
                clipContent = true,
                backgroundSizing = BackgroundSizing.InnerBorderEdge,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        color = infoBarColors.iconColor.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                val heroGlyph = when (tone) {
                                    StatusHeroTone.Success -> FluentIcons.Regular.FluentShieldCheckmarkRegular
                                    StatusHeroTone.Warning -> FluentIcons.Regular.FluentWarningRegular
                                    StatusHeroTone.Danger -> FluentIcons.Regular.FluentShieldErrorRegular
                                    StatusHeroTone.Neutral -> FluentIcons.Regular.FluentInfoRegular
                                }
                                io.github.composefluent.component.Icon(
                                    imageVector = heroGlyph,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = infoBarColors.iconColor,
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                WrapSafeText(
                                    text = title,
                                    style = FluentTheme.typography.subtitle.copy(
                                        fontSize = 18.sp,
                                        lineHeight = 24.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = contentColor,
                                )
                                WrapSafeText(
                                    text = summary,
                                    style = FluentTheme.typography.body,
                                    color = secondaryColor,
                                )
                            }
                        }
                        metaContent?.invoke(this, contentColor)
                    }
                    actionContent?.let { action ->
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 1.dp,
                            color = colors.stroke.divider.default,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .background(if (actionPressed) colors.subtleFill.secondary else Color.Transparent)
                                .then(
                                    if (onClick != null) {
                                        Modifier.clickable(
                                            interactionSource = actionInteraction,
                                            indication = null,
                                            role = Role.Button,
                                            onClick = onClick,
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            action(contentColor)
                        }
                    }
                }
            }
        }

        UiMode.Material -> {
            val containerColor = when (tone) {
                StatusHeroTone.Danger -> MaterialTheme.colorScheme.errorContainer
                StatusHeroTone.Warning -> MaterialTheme.colorScheme.tertiaryContainer
                StatusHeroTone.Success -> MaterialTheme.colorScheme.secondaryContainer
                StatusHeroTone.Neutral -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val contentColor =
                materialContentColor ?: MaterialTheme.colorScheme.contentColorFor(containerColor)
            Surface(
                onClick = onClick ?: {},
                enabled = onClick != null,
                modifier = modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = containerColor,
                contentColor = contentColor,
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .background(contentColor.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(32.dp))
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = contentColor,
                            )
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor.copy(alpha = 0.70f),
                            )
                        }
                    }
                    metaContent?.let { content ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                        ) { content(contentColor) }
                    }
                    actionContent?.let { content ->
                        Column(modifier = Modifier.fillMaxWidth()) { content(contentColor) }
                    }
                }
            }
        }
    }
}
