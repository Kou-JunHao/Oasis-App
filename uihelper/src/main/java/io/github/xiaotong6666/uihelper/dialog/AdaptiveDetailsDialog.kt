/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.LocalGlasmioLazyDetailRows
import io.github.xiaotong6666.uihelper.adaptive.WrapSafeText
import io.github.xiaotong6666.uihelper.adaptive.adaptiveValue
import io.github.xiaotong6666.uihelper.fluent.FluentDetailsDialog
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import top.yukonga.miuix.kmp.window.WindowDialog
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton

/**
 * Native details-dialog shell with an app-owned body.
 *
 * Business content stays in the caller. uihelper only owns each skin's dialog window, Material
 * header, size contract and close affordance.
 */
@Composable
fun AdaptiveDetailsDialog(
    show: Boolean,
    title: String,
    summary: String,
    icon: ImageVector,
    closeLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onDismissFinished: () -> Unit = {},
    maxWidth: Dp = 560.dp,
    miuixMaxHeight: Dp = 560.dp,
    materialMaxHeight: Dp = 720.dp,
    materialTitleStyle: TextStyle = MaterialTheme.typography.titleLargeEmphasized,
    content: @Composable ColumnScope.() -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> WindowDialog(
            show = show,
            title = title,
            summary = summary,
            onDismissRequest = onDismiss,
            onDismissFinished = onDismissFinished,
            maxWidth = maxWidth,
        ) {
            Column(
                modifier = modifier.fillMaxWidth().heightIn(max = miuixMaxHeight),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                content()
                MiuixTextButton(
                    text = closeLabel,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        UiMode.Glasmio -> GlasmioDetailSheet(
            title = title,
            closeLabel = closeLabel,
            onDismiss = onDismiss,
            visible = show,
            modifier = modifier,
            scrollContent = false,
            fitContent = false,
            onDismissFinished = onDismissFinished,
        ) {
            GlasmioDetailsSummary(icon, summary)
            content()
        }

        UiMode.Fluent -> FluentDetailsDialog(
            show = show,
            title = title,
            summary = summary,
            icon = icon,
            closeLabel = closeLabel,
            onDismiss = onDismiss,
            modifier = modifier,
            onDismissFinished = onDismissFinished,
            maxWidth = maxWidth,
            maxHeight = materialMaxHeight,
            content = content,
        )

        UiMode.Material -> {
            if (!show) return
            Dialog(onDismissRequest = onDismiss) {
                Card(
                    modifier = modifier.fillMaxWidth().heightIn(max = materialMaxHeight),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                shape = MaterialTheme.shapes.large,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(12.dp).size(22.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                WrapSafeText(
                                    text = title,
                                    style = materialTitleStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                WrapSafeText(
                                    text = summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        content()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = onDismiss) {
                                WrapSafeText(
                                    text = closeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** A single lazy list owns scrolling, including the native sheet's toolbar edge. */
@Composable
fun AdaptiveLazyDetailsDialog(
    show: Boolean,
    title: String,
    summary: String,
    icon: ImageVector,
    closeLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    materialTitleStyle: TextStyle = MaterialTheme.typography.titleLargeEmphasized,
    content: LazyListScope.() -> Unit,
) {
    if (LocalUiMode.current == UiMode.Glasmio) {
        CompositionLocalProvider(LocalGlasmioLazyDetailRows provides true) {
            GlasmioLazyDetailSheet(
                title = title,
                closeLabel = closeLabel,
                onDismiss = onDismiss,
                modifier = modifier,
                visible = show,
                summary = { GlasmioDetailsSummary(icon, summary) },
                content = content,
            )
        }
        return
    }

    val maxListHeight = adaptiveValue(material = 500.dp, miuix = 440.dp)
    AdaptiveDetailsDialog(
        show = show,
        title = title,
        summary = summary,
        icon = icon,
        closeLabel = closeLabel,
        onDismiss = onDismiss,
        modifier = modifier,
        materialTitleStyle = materialTitleStyle,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = maxListHeight),
            content = content,
        )
    }
}

/**
 * An explicit opt-in for lazy details hosted by AdaptiveNavigationShell. Only its standard
 * MIUIX OS4 popup host uses native glass; other hosts retain the existing window behavior.
 */
@Composable
fun AdaptiveShellLazyDetailsDialog(
    show: Boolean,
    title: String,
    summary: String,
    icon: ImageVector,
    closeLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    materialTitleStyle: TextStyle = MaterialTheme.typography.titleLargeEmphasized,
    content: LazyListScope.() -> Unit,
) {
    if (!LocalMiuixShellGlassDetailsAvailable.current || !isMiuixGlassDetailsDialogActive()) {
        AdaptiveLazyDetailsDialog(
            show = show,
            title = title,
            summary = summary,
            icon = icon,
            closeLabel = closeLabel,
            onDismiss = onDismiss,
            modifier = modifier,
            materialTitleStyle = materialTitleStyle,
            content = content,
        )
        return
    }
    MiuixGlassDetailsDialog(
        show = show,
        title = title,
        onDismissRequest = onDismiss,
        maxContentHeight = 560.dp,
        summary = summary,
        maxWidth = 560.dp,
        modifier = modifier,
        actions = {
            MiuixGlassDetailsAction(
                label = closeLabel,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = 440.dp),
            content = content,
        )
    }
}

@Composable
private fun GlasmioDetailsSummary(icon: ImageVector, summary: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        WrapSafeText(text = summary, style = MaterialTheme.typography.bodyMedium)
    }
}
