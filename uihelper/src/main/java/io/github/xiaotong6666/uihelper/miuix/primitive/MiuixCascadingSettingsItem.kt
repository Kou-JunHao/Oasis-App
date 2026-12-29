/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

package io.github.xiaotong6666.uihelper.miuix.primitive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.chrome.miuixGlassStyle
import io.github.xiaotong6666.uihelper.miuix.effect.LocalMiuixBlurBackdrop
import io.github.xiaotong6666.uihelper.mode.isMiuixOs4Active
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownDefaults
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** A leaf choice or a parent with one level of secondary choices. */
data class MiuixCascadingSettingsOption(
    val label: String,
    val selected: Boolean = false,
    val enabled: Boolean = true,
    val children: List<MiuixCascadingSettingsOption> = emptyList(),
    val onClick: (() -> Unit)? = null,
)

/** A native MIUIX setting and cascading popup; place inside a MIUIX Scaffold. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun MiuixCascadingSettingsItem(
    title: String,
    description: String,
    valueLabel: String,
    options: List<MiuixCascadingSettingsOption>,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    if (options.isEmpty()) return

    val backdrop = LocalMiuixBlurBackdrop.current
    val os4 = isMiuixOs4Active()
    val host = LocalMiuixGlassCascadeHost.current
    val expandedState = remember(host) { mutableStateOf(false) }
    var expanded by expandedState
    val hapticFeedback = LocalHapticFeedback.current
    val entries = remember(options, host, hapticFeedback) {
        val confirmSelection = host?.let { { hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm) } }
        listOf(
            DropdownEntry(
                items = options.map {
                    it.toDropdownItem(includeChildren = true, confirmSelection = confirmSelection)
                },
            ),
        )
    }
    val anchor = if (host != null) rememberGlassPopupAnchor() else null
    val glassMenu = if (anchor != null && host != null) {
        val currentEntries by rememberUpdatedState(entries)
        val currentValueLabel by rememberUpdatedState(valueLabel)
        remember(anchor, expandedState) {
            val menu: @Composable BoxScope.() -> Unit = {
                GlassIconDropdownMenu(
                    show = expandedState.value,
                    onDismissRequest = { expandedState.value = false },
                    anchor = anchor,
                    anchorContent = {
                        Row(
                            modifier = Modifier.clearAndSetSemantics {},
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CascadingValue(currentValueLabel)
                        }
                    },
                    entries = currentEntries,
                    backdrop = host.backdrop,
                    visuals = GlassPopupDefaults.visuals(style = miuixGlassStyle()),
                    collapseOnSelection = true,
                )
            }
            menu
        }
    } else {
        null
    }
    if (host != null && glassMenu != null) {
        DisposableEffect(host, glassMenu) {
            onDispose { host.remove(glassMenu) }
        }
    }
    Box(modifier = modifier) {
        BasicComponent(
            title = title,
            summary = description,
            startAction = icon?.let {
                {
                    Icon(
                        imageVector = resolveMiuixIcon(it),
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                        tint = MiuixTheme.colorScheme.onBackground,
                    )
                }
            },
            endActions = {
                if (anchor == null) {
                    CascadingValue(valueLabel)
                    OverlayCascadingListPopup(
                        show = expanded,
                        entries = entries,
                        onDismissRequest = { expanded = false },
                        surface = if (os4) {
                            glassSurface(backdrop = backdrop, visuals = GlassPopupDefaults.visuals(style = miuixGlassStyle()))
                        } else {
                            null
                        },
                    )
                } else {
                    Row(
                        modifier = Modifier.glassPopupAnchor(anchor, cornerRadius = GlassDropdownDefaults.StartCornerRadius),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CascadingValue(valueLabel)
                    }
                }
            },
            onClick = {
                expanded = !expanded
                if (expanded) {
                    if (glassMenu != null) host?.show(glassMenu)
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                }
            },
            role = Role.DropdownList,
            holdDownState = expanded,
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun RowScope.CascadingValue(valueLabel: String) {
    val secondaryColor = MiuixTheme.colorScheme.onSurfaceVariantActions
    Text(
        text = valueLabel,
        modifier = Modifier.padding(end = 8.dp).weight(1f, fill = false),
        color = secondaryColor,
        fontSize = MiuixTheme.textStyles.body2.fontSize,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    DropdownArrowEndAction(actionColor = secondaryColor)
}

internal val LocalMiuixGlassCascadeHost = staticCompositionLocalOf<MiuixGlassCascadeHost?> { null }

/** Keeps the native exit transition composed above the recorded page, without a modal hit layer. */
@Stable
internal class MiuixGlassCascadeHost(private val sceneBackdrop: State<Backdrop?>) {
    val backdrop: Backdrop? get() = sceneBackdrop.value

    private var menu by mutableStateOf<(@Composable BoxScope.() -> Unit)?>(null)

    fun show(content: @Composable BoxScope.() -> Unit) {
        menu = content
    }

    fun remove(content: @Composable BoxScope.() -> Unit) {
        if (menu === content) menu = null
    }

    @Suppress("ktlint:standard:function-naming")
    @Composable
    fun Content() {
        val content = menu ?: return
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            key(content) { content() }
        }
    }
}

internal fun MiuixCascadingSettingsOption.toDropdownItem(
    includeChildren: Boolean,
    confirmSelection: (() -> Unit)?,
): DropdownItem = DropdownItem(
    text = label,
    enabled = enabled,
    selected = selected,
    onClick = onClick?.let { action ->
        if (confirmSelection != null && enabled && !selected && children.isEmpty()) {
            {
                action()
                confirmSelection()
            }
        } else {
            action
        }
    },
    children = if (includeChildren) {
        children.map { it.toDropdownItem(includeChildren = false, confirmSelection = confirmSelection) }
    } else {
        null
    },
)
