/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.WrapSafeText
import io.github.xiaotong6666.uihelper.fluent.FluentUpdatePromptDialog
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode

/** Cross-skin update prompt. Fetching, downloading and version semantics remain caller-owned. */
@Composable
fun UpdatePromptDialog(
    show: Boolean,
    title: String,
    summary: String,
    metadata: List<UpdatePromptMetadata>,
    changesTitle: String,
    changes: List<UpdatePromptChange>,
    dismissLabel: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    moreChangesLabel: String? = null,
    viewAllLabel: String? = null,
    onViewAll: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> UpdatePromptDialogMiuix(
            show = show,
            title = title,
            summary = summary,
            metadata = metadata,
            changesTitle = changesTitle,
            changes = changes,
            dismissLabel = dismissLabel,
            confirmLabel = confirmLabel,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
            modifier = modifier,
            confirmEnabled = confirmEnabled,
            moreChangesLabel = moreChangesLabel,
            viewAllLabel = viewAllLabel,
            onViewAll = onViewAll,
            onDismissFinished = onDismissFinished,
        )

        UiMode.Glasmio -> GlasmioDetailSheet(
            title = title,
            closeLabel = dismissLabel,
            onDismiss = onDismiss,
            visible = show,
            modifier = modifier,
            onDismissFinished = { onDismissFinished?.invoke() },
            actions = {
                AdaptiveButton(
                    onClick = onConfirm,
                    enabled = confirmEnabled,
                    prominent = true,
                    modifier = Modifier.fillMaxWidth(),
                ) { WrapSafeText(confirmLabel) }
                if (onViewAll != null && viewAllLabel != null) {
                    AdaptiveButton(onClick = onViewAll, modifier = Modifier.fillMaxWidth()) {
                        WrapSafeText(viewAllLabel)
                    }
                }
            },
        ) {
            WrapSafeText(summary, style = MaterialTheme.typography.titleLarge)
            metadata.forEach { item ->
                WrapSafeText(item.label, style = MaterialTheme.typography.bodySmall)
                WrapSafeText(
                    item.value,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = if (item.monospace) FontFamily.Monospace else null,
                    ),
                )
            }
            WrapSafeText(changesTitle, style = MaterialTheme.typography.titleMedium)
            changes.forEach { change ->
                WrapSafeText(listOfNotNull(change.reference, change.title).joinToString("  "))
            }
            moreChangesLabel?.let { WrapSafeText(it, style = MaterialTheme.typography.bodySmall) }
        }

        UiMode.Fluent -> FluentUpdatePromptDialog(
            show = show,
            title = title,
            summary = summary,
            metadata = metadata,
            changesTitle = changesTitle,
            changes = changes,
            dismissLabel = dismissLabel,
            confirmLabel = confirmLabel,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
            modifier = modifier,
            confirmEnabled = confirmEnabled,
            moreChangesLabel = moreChangesLabel,
            viewAllLabel = viewAllLabel,
            onViewAll = onViewAll,
            onDismissFinished = onDismissFinished,
        )

        UiMode.Material -> UpdatePromptDialogMaterial(
            show = show,
            title = title,
            summary = summary,
            metadata = metadata,
            changesTitle = changesTitle,
            changes = changes,
            dismissLabel = dismissLabel,
            confirmLabel = confirmLabel,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
            modifier = modifier,
            confirmEnabled = confirmEnabled,
            moreChangesLabel = moreChangesLabel,
            viewAllLabel = viewAllLabel,
            onViewAll = onViewAll,
        )
    }
}
