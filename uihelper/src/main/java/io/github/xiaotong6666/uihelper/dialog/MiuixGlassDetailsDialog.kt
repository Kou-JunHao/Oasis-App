/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardActionGroup
import io.github.xiaotong6666.uihelper.adaptive.CardActionMeasurement
import io.github.xiaotong6666.uihelper.chrome.LocalAppChromeState
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4ChromeActive
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal val LocalMiuixShellGlassDetailsAvailable = staticCompositionLocalOf { false }

/** Use the native OS4 dialog, including its static material when live sampling is unavailable. */
@Composable
@ReadOnlyComposable
fun isMiuixGlassDetailsDialogActive(): Boolean = isMiuixOs4ChromeActive()

/**
 * Native OS4 details panel inside a MIUIX Scaffold. Keep it composed until [onDismissFinished]
 * if the caller retains data for the hide transition. The body can weight its own scrollable
 * content so the caller's actions always have space; the dialog never adds another scroll owner.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun MiuixGlassDetailsDialog(
    show: Boolean,
    title: String,
    onDismissRequest: () -> Unit,
    maxContentHeight: Dp,
    summary: String? = null,
    onDismissFinished: (() -> Unit)? = null,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    // The shell records the page below its popup host, not this dialog or its scrim.
    val backdrop = LocalMiuixBlurBackdrop.current
        .takeUnless { LocalAppChromeState.current?.spec?.consumeOuterScroll == true }
    GlassDialog(
        show = show,
        title = title,
        summary = summary,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        maxWidth = maxWidth,
        backdrop = backdrop,
    ) {
        Column(
            modifier = modifier.fillMaxWidth().heightIn(max = maxContentHeight),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
            actions()
        }
    }
}

/** A native OS4 action. Long localized labels may wrap without clipping. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun MiuixGlassDetailsAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
) {
    MiuixGlassDetailsAction(label, onClick, modifier, primary, enabled = true)
}

@Suppress("ktlint:standard:function-naming")
@Composable
internal fun MiuixGlassDetailsAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean,
) {
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = if (primary) GlassDialogButtonRole.Primary else GlassDialogButtonRole.Normal,
    ) {
        Text(
            text = label,
            textAlign = TextAlign.Center,
            style = MiuixTheme.textStyles.button,
        )
    }
}

/** Lays out text-only native glass actions without measuring for a nonexistent icon. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun MiuixGlassDialogActionGroup(
    labels: List<String>,
    modifier: Modifier = Modifier,
    spacing: Dp = 12.dp,
    stackedSpacing: Dp = spacing,
    reverseStacked: Boolean = false,
    content: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    val buttonStyle = MiuixTheme.textStyles.button
    AdaptiveCardActionGroup(
        measurements = labels.map { label ->
            CardActionMeasurement(
                label = label,
                textStyle = buttonStyle,
                contentPadding = GlassDialogButtonDefaults.InsideMargin,
                minimumWidth = GlassDialogButtonDefaults.MinWidth,
            )
        },
        weights = List(labels.size) { 1f },
        modifier = modifier,
        spacing = spacing,
        stackedSpacing = stackedSpacing,
        reverseStacked = reverseStacked,
    ) { index, actionModifier, _ -> content(index, actionModifier) }
}
