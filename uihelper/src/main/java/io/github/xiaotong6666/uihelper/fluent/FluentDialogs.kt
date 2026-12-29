/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.composefluent.FluentTheme
import io.github.composefluent.background.BackgroundSizing
import io.github.composefluent.background.Layer
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.ExpanderItemSeparator
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.RadioButton
import io.github.composefluent.component.Text
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.WrapSafeText
import io.github.xiaotong6666.uihelper.dialog.ConfirmDialogMessageContent
import io.github.xiaotong6666.uihelper.dialog.ConfirmDialogVisuals
import io.github.xiaotong6666.uihelper.dialog.DefaultConfirmDialogMessage
import io.github.xiaotong6666.uihelper.dialog.UpdatePromptChange
import io.github.xiaotong6666.uihelper.dialog.UpdatePromptMetadata
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import io.github.composefluent.LocalContentColor as FluentLocalContentColor

/**
 * Authentic Windows 11 ContentDialog container backed by Android's [Dialog] so it respects
 * narrow phone widths and system Back gestures while preserving the WinUI 3 split body/footer bar.
 */
@Composable
fun FluentContentDialogShell(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 448.dp,
    maxHeight: Dp = 680.dp,
    dismissOnClickOutside: Boolean = true,
    dismissOnBackPress: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    body: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = dismissOnClickOutside,
            dismissOnBackPress = dismissOnBackPress,
        ),
    ) {
        FluentContent {
            val colors = FluentTheme.colors
            val footerBg = colors.background.solid.base
            val bodyBg = colors.background.layer.alt.compositeOver(footerBg)
            Layer(
                modifier = modifier
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .widthIn(max = maxWidth)
                    .fillMaxWidth()
                    .heightIn(max = maxHeight),
                shape = FluentTheme.shapes.overlay,
                color = bodyBg,
                border = BorderStroke(1.dp, colors.stroke.surface.flyout),
                elevation = 24.dp,
                backgroundSizing = BackgroundSizing.InnerBorderEdge,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .background(bodyBg)
                            .padding(24.dp),
                    ) {
                        CompositionLocalProvider(MaterialLocalContentColor provides colors.text.text.primary) {
                            body()
                        }
                    }
                    if (footer != null) {
                        ExpanderItemSeparator()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(footerBg)
                                .padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            content = footer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FluentAccentButtonLabel(text: String) {
    // Keep wrap-safe accessibility text but inherit the native button's current visual state.
    WrapSafeText(text = text, color = FluentLocalContentColor.current, maxLines = 1)
}

@Composable
internal fun FluentDecisionDialog(
    show: Boolean,
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismissButton: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    if (!show) return
    FluentContentDialogShell(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        footer = {
            AccentButton(
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
            ) {
                FluentAccentButtonLabel(confirmLabel)
            }
            Button(
                onClick = onDismissButton,
                modifier = Modifier.weight(1f),
            ) {
                WrapSafeText(text = dismissLabel, maxLines = 1)
            }
        },
    ) {
        val colors = FluentTheme.colors
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            icon?.let {
                AdaptiveIcon(it, null, Modifier.size(22.dp), tint = colors.fillAccent.default)
            }
            WrapSafeText(
                text = title,
                style = FluentTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
                color = colors.text.text.primary,
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            WrapSafeText(
                text = message,
                style = FluentTheme.typography.body,
                color = colors.text.text.secondary,
            )
        }
    }
}

@Composable
internal fun FluentDetailsDialog(
    show: Boolean,
    title: String,
    summary: String,
    icon: ImageVector,
    closeLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onDismissFinished: () -> Unit = {},
    maxWidth: Dp = 560.dp,
    maxHeight: Dp = 720.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!show) return
    DisposableEffect(Unit) {
        onDispose { onDismissFinished() }
    }
    FluentContentDialogShell(
        onDismissRequest = onDismiss,
        modifier = modifier,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        footer = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                WrapSafeText(text = closeLabel, maxLines = 1)
            }
        },
    ) {
        val colors = FluentTheme.colors
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Layer(
                modifier = Modifier.size(36.dp),
                shape = FluentTheme.shapes.control,
                color = colors.subtleFill.secondary,
                border = BorderStroke(0.5.dp, colors.stroke.card.default),
                backgroundSizing = BackgroundSizing.InnerBorderEdge,
            ) {
                Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    AdaptiveIcon(icon, null, Modifier.size(20.dp), tint = colors.fillAccent.default)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                WrapSafeText(
                    text = title,
                    style = FluentTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.text.text.primary,
                )
                if (summary.isNotBlank()) {
                    WrapSafeText(
                        text = summary,
                        style = FluentTheme.typography.caption,
                        color = colors.text.text.secondary,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
internal fun FluentUpdatePromptDialog(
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
    if (!show) return
    if (onDismissFinished != null) {
        DisposableEffect(Unit) { onDispose { onDismissFinished() } }
    }
    FluentContentDialogShell(
        onDismissRequest = onDismiss,
        modifier = modifier,
        maxWidth = 520.dp,
        footer = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AccentButton(
                        onClick = onConfirm,
                        disabled = !confirmEnabled,
                        modifier = Modifier.weight(1f),
                    ) {
                        FluentAccentButtonLabel(confirmLabel)
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    ) {
                        WrapSafeText(text = dismissLabel, maxLines = 1)
                    }
                }
                if (onViewAll != null && viewAllLabel != null) {
                    Button(onClick = onViewAll, modifier = Modifier.fillMaxWidth()) {
                        WrapSafeText(text = viewAllLabel, maxLines = 1)
                    }
                }
            }
        },
    ) {
        val colors = FluentTheme.colors
        WrapSafeText(
            text = title,
            style = FluentTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
            color = colors.text.text.primary,
        )
        Spacer(Modifier.height(6.dp))
        WrapSafeText(
            text = summary,
            style = FluentTheme.typography.body,
            color = colors.text.text.secondary,
        )
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (metadata.isNotEmpty()) {
                FluentCardLayer(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = FluentTheme.cornerRadius.control,
                    color = colors.subtleFill.secondary,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        metadata.forEachIndexed { index, item ->
                            if (index > 0) {
                                ExpanderItemSeparator()
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                WrapSafeText(
                                    text = item.label,
                                    style = FluentTheme.typography.caption,
                                    color = colors.text.text.secondary,
                                )
                                WrapSafeText(
                                    text = item.value,
                                    style = FluentTheme.typography.body.copy(
                                        fontFamily = if (item.monospace) FontFamily.Monospace else null,
                                    ),
                                    color = colors.text.text.primary,
                                )
                            }
                        }
                    }
                }
            }
            if (changes.isNotEmpty()) {
                WrapSafeText(
                    text = changesTitle,
                    style = FluentTheme.typography.bodyStrong,
                    color = colors.text.text.primary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    changes.forEach { change ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", style = FluentTheme.typography.body, color = colors.fillAccent.default)
                            WrapSafeText(
                                text = listOfNotNull(change.reference, change.title).joinToString("  "),
                                style = FluentTheme.typography.body,
                                color = colors.text.text.primary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            moreChangesLabel?.let {
                WrapSafeText(
                    text = it,
                    style = FluentTheme.typography.caption,
                    color = colors.text.text.secondary,
                )
            }
        }
    }
}

@Composable
internal fun FluentLoadingDialog(showDialog: State<Boolean>, message: State<String?>) {
    if (!showDialog.value) return
    val loadingMessage = message.value
    FluentContentDialogShell(
        onDismissRequest = {},
        maxWidth = if (loadingMessage.isNullOrBlank()) 140.dp else 360.dp,
        dismissOnClickOutside = false,
        dismissOnBackPress = false,
    ) {
        if (loadingMessage.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                ProgressRing(size = 32.dp)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(size = 28.dp)
                Spacer(Modifier.width(16.dp))
                Text(
                    text = loadingMessage,
                    style = FluentTheme.typography.body,
                    color = FluentTheme.colors.text.text.primary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
internal fun FluentConfirmDialog(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: State<Boolean>,
    messageContent: ConfirmDialogMessageContent?,
) {
    if (!showDialog.value) return
    FluentContentDialogShell(
        onDismissRequest = dismiss,
        footer = {
            AccentButton(onClick = confirm, modifier = Modifier.weight(1f)) {
                FluentAccentButtonLabel(visuals.confirm ?: stringResource(android.R.string.ok))
            }
            if (visuals.dismiss != null) {
                Button(onClick = dismiss, modifier = Modifier.weight(1f)) {
                    WrapSafeText(visuals.dismiss, maxLines = 1)
                }
            }
        },
    ) {
        WrapSafeText(
            text = visuals.title,
            style = FluentTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
            color = FluentTheme.colors.text.text.primary,
        )
        visuals.content?.let {
            Spacer(Modifier.height(12.dp))
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (messageContent != null) {
                    messageContent(visuals)
                } else {
                    DefaultConfirmDialogMessage(visuals)
                }
            }
        }
    }
}

@Composable
internal fun FluentRadioSelectionDialog(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    FluentContentDialogShell(
        onDismissRequest = onDismiss,
        maxWidth = 400.dp,
        footer = {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                WrapSafeText(stringResource(android.R.string.cancel), maxLines = 1)
            }
        },
    ) {
        WrapSafeText(
            text = title,
            style = FluentTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
            color = FluentTheme.colors.text.text.primary,
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(FluentTheme.shapes.control)
                        .selectable(
                            selected = selected,
                            role = Role.RadioButton,
                            onClick = { onItemSelected(index) },
                        )
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = selected, onClick = null)
                    Text(
                        text = label,
                        style = FluentTheme.typography.body,
                        color = FluentTheme.colors.text.text.primary,
                    )
                }
            }
        }
    }
}
