/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License").
 */
@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.ButtonColor
import io.github.composefluent.component.ButtonDefaults
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text

/** Standard Fluent icon-only toolbar button tinted with the active Windows accent blue. */
@Composable
fun FluentGraphicButton(
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FluentContent {
        Button(onClick = onClick, modifier = modifier.size(40.dp), iconOnly = true) {
            Icon(
                painter = painter,
                contentDescription = contentDescription,
                modifier = Modifier.size(18.dp),
                tint = FluentTheme.colors.fillAccent.default,
            )
        }
    }
}

/**
 * Standard neutral Fluent action button backed by [FluentTheme.colors.controlSolid] so it stays
 * crisp and untinted even on semantic InfoBar surfaces, preserving native control bevel borders.
 */
@Composable
fun FluentSecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    FluentContent {
        val colors = FluentTheme.colors
        val buttonColors = ButtonDefaults.buttonColors(
            default = ButtonColor(
                fillColor = colors.controlSolid.default,
                contentColor = colors.text.text.primary,
                borderBrush = colors.borders.control,
            ),
            hovered = ButtonColor(
                fillColor = colors.background.solid.tertiary,
                contentColor = colors.text.text.primary,
                borderBrush = colors.borders.control,
            ),
            pressed = ButtonColor(
                fillColor = colors.background.solid.secondary,
                contentColor = colors.text.text.secondary,
                borderBrush = SolidColor(colors.stroke.control.default),
            ),
        )
        Button(
            onClick = onClick,
            modifier = modifier,
            buttonColors = buttonColors,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = resolveFluentIcon(icon),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colors.text.text.primary,
                )
            }
            Text(
                text = text,
                style = FluentTheme.typography.body.copy(fontWeight = FontWeight.Medium),
                color = colors.text.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
