/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.composefluent.FluentTheme
import io.github.composefluent.background.BackgroundSizing
import io.github.composefluent.background.Layer
import io.github.composefluent.component.Icon
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Copy

/**
 * Monospace Fluent container for raw technical probe evidence/logs using exclusively
 * compose-fluent-ui theme tokens (surface, stroke, shape, typography, and SubtleButton copy action).
 */
@Composable
fun FluentEvidenceContainer(
    lines: List<String>,
    onCopy: (() -> Unit)? = null,
    copyContentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    if (lines.isEmpty()) return
    FluentContent {
        val colors = FluentTheme.colors
        Layer(
            modifier = modifier.fillMaxWidth(),
            shape = FluentTheme.shapes.control,
            color = colors.background.card.secondary,
            border = BorderStroke(1.dp, colors.stroke.card.default),
            clipContent = true,
            backgroundSizing = BackgroundSizing.InnerBorderEdge,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                SelectionContainer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(
                            start = 10.dp,
                            top = 8.dp,
                            bottom = 8.dp,
                            end = if (onCopy != null) 40.dp else 10.dp,
                        ),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        lines.forEach { line ->
                            Text(
                                text = line,
                                style = FluentTheme.typography.caption.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    lineHeight = 17.sp,
                                ),
                                color = colors.text.text.secondary,
                                softWrap = false,
                            )
                        }
                    }
                }
                if (onCopy != null) {
                    SubtleButton(
                        onClick = onCopy,
                        iconOnly = true,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(30.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Regular.Copy,
                            contentDescription = copyContentDescription,
                            modifier = Modifier.size(14.dp),
                            tint = colors.text.text.secondary,
                        )
                    }
                }
            }
        }
    }
}
