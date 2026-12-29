/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.composefluent.FluentTheme
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.miuix.primitive.resolveMiuixIcon
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon

/**
 * Diagnostic/detail value row shared by utility-style apps.
 *
 * MIUIX deliberately stacks label/value to avoid intrinsic-width measurement of long identifiers;
 * Material keeps the compact labeled-value layout. Domain status stays with the caller via [icon].
 */
@Composable
fun AdaptiveDetailValueRow(
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    valueModifier: Modifier = Modifier,
    detail: String? = null,
    detailMonospace: Boolean = false,
    materialVerticalPadding: Dp = 12.dp,
    materialLabelStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    materialValueStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    materialDetailStyle: TextStyle = MaterialTheme.typography.bodyMedium,
) {
    AdaptiveContent(
        miuix = {
            Column(
                modifier = modifier.fillMaxWidth().padding(vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WrapSafeText(
                    text = label,
                    modifier = Modifier.fillMaxWidth(),
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MiuixIcon(
                        imageVector = resolveMiuixIcon(icon),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.padding(top = 2.dp).size(16.dp),
                    )
                    WrapSafeText(
                        text = value,
                        modifier = Modifier.weight(1f).then(valueModifier),
                        style = MiuixTheme.textStyles.body1.copy(lineHeight = 22.sp),
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                }
                detail?.takeIf { it.isNotBlank() }?.let { raw ->
                    WrapSafeText(
                        text = raw,
                        modifier = Modifier.fillMaxWidth().padding(start = 24.dp),
                        style = MiuixTheme.textStyles.body2.copy(
                            fontFamily = if (detailMonospace) FontFamily.Monospace else null,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                        ),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        },
        glasmio = {
            GlasmioContent {
                val colors = LocalGlassColors.current
                Row(
                    modifier = modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .padding(vertical = materialVerticalPadding),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AdaptiveIcon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.padding(top = 2.dp).size(18.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(label, Modifier.fillMaxWidth(), color = colors.secondaryContent, style = IosTypography.subheadline)
                        Text(value, Modifier.fillMaxWidth().then(valueModifier), color = colors.content, style = IosTypography.body)
                        detail?.takeIf { it.isNotBlank() }?.let { raw ->
                            Text(
                                raw,
                                modifier = Modifier.fillMaxWidth(),
                                color = colors.secondaryContent,
                                style = if (detailMonospace) {
                                    IosTypography.footnote.copy(fontFamily = FontFamily.Monospace)
                                } else {
                                    IosTypography.footnote
                                },
                            )
                        }
                    }
                }
            }
        },
        fluent = {
            FluentContent {
                val colors = FluentTheme.colors
                val stackValueBelow = value.contains('\n') || value.length > 28
                val isSingleLine = !stackValueBelow && detail.isNullOrBlank()
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                    if (stackValueBelow) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.padding(top = 2.dp).size(20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                AdaptiveIcon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                WrapSafeText(
                                    text = label,
                                    modifier = Modifier.fillMaxWidth(),
                                    style = FluentTheme.typography.bodyStrong.copy(fontSize = 13.sp, lineHeight = 19.sp),
                                    color = colors.text.text.primary,
                                )
                                WrapSafeText(
                                    text = value,
                                    modifier = Modifier.fillMaxWidth().then(valueModifier),
                                    style = FluentTheme.typography.caption.copy(
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp,
                                    ),
                                    color = colors.text.text.secondary,
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = if (isSingleLine) Alignment.CenterVertically else Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier
                                    .then(if (isSingleLine) Modifier else Modifier.padding(top = 2.dp))
                                    .size(20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                AdaptiveIcon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            WrapSafeText(
                                text = label,
                                modifier = Modifier.weight(0.45f),
                                style = FluentTheme.typography.body.copy(fontSize = 13.sp, lineHeight = 19.sp),
                                color = colors.text.text.secondary,
                            )
                            WrapSafeText(
                                text = value,
                                modifier = Modifier.weight(0.55f).then(valueModifier),
                                style = FluentTheme.typography.body.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = colors.text.text.primary,
                                textAlign = TextAlign.End,
                            )
                        }
                    }
                    detail?.takeIf { it.isNotBlank() }?.let { raw ->
                        WrapSafeText(
                            text = raw,
                            modifier = Modifier.fillMaxWidth().padding(start = 30.dp, top = 2.dp),
                            style = FluentTheme.typography.caption.copy(
                                fontFamily = if (detailMonospace) FontFamily.Monospace else null,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            ),
                            color = colors.text.text.secondary,
                        )
                    }
                }
            }
        },
        material = {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(vertical = materialVerticalPadding),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.padding(top = 2.dp).size(18.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    WrapSafeText(
                        text = label,
                        modifier = Modifier.fillMaxWidth(),
                        style = materialLabelStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    WrapSafeText(
                        text = value,
                        modifier = Modifier.fillMaxWidth().then(valueModifier),
                        style = materialValueStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    detail?.takeIf { it.isNotBlank() }?.let { raw ->
                        WrapSafeText(
                            text = raw,
                            modifier = Modifier.fillMaxWidth(),
                            style = if (detailMonospace) {
                                materialDetailStyle.copy(fontFamily = FontFamily.Monospace)
                            } else {
                                materialDetailStyle
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
    )
}
