/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License").
 */
@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardActionGroup

/** Android modal with the Fluent ContentDialog primary/close footer and an app-owned body. */
@Composable
fun FluentPrimaryActionDialog(
    title: String,
    primaryLabel: String,
    closeLabel: String,
    onPrimary: () -> Unit,
    onDismiss: () -> Unit,
    primaryIcon: Painter? = null,
    onDismissFinished: () -> Unit = {},
    body: @Composable ColumnScope.() -> Unit,
) {
    val finishDismiss by rememberUpdatedState(onDismissFinished)
    DisposableEffect(Unit) { onDispose { finishDismiss() } }

    FluentContentDialogShell(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { paneTitle = title },
        footer = {
            AdaptiveCardActionGroup(
                labels = listOf(primaryLabel, closeLabel),
                weights = listOf(1f, 1f),
                modifier = Modifier.fillMaxWidth(),
                spacing = 8.dp,
                labelStyle = FluentTheme.typography.body,
            ) { index, modifier ->
                if (index == 0) {
                    AccentButton(onClick = onPrimary, modifier = modifier) {
                        primaryIcon?.let { Icon(painter = it, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        Text(primaryLabel)
                    }
                } else {
                    Button(onClick = onDismiss, modifier = modifier) { Text(closeLabel) }
                }
            }
        },
        body = body,
    )
}
