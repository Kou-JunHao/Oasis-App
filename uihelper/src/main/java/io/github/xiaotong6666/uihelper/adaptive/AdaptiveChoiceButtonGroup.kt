/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0 (the "License");
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.ui.GlasmioSegmentedControl
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.miuix.primitive.MiuixHorizontalSingleChoiceTabs
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import io.github.composefluent.component.SegmentedButton as FluentSegmentedButton
import io.github.composefluent.component.SegmentedControl as FluentSegmentedControl
import io.github.composefluent.component.SegmentedItemPosition as FluentSegmentedItemPosition
import top.yukonga.miuix.kmp.basic.Text as MiuixText

/**
 * Equal-width single-choice buttons using each skin's native selection treatment.
 *
 * Material uses the connected expressive toggle group while MIUIX uses native buttons with the
 * selected item promoted to the primary treatment. The caller owns only labels and selection.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdaptiveSingleChoiceButtonGroup(
    labels: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (labels.isEmpty()) return

    when (LocalUiMode.current) {
        UiMode.Glasmio -> GlasmioContent {
            GlasmioSegmentedControl(
                items = labels.mapIndexed { index, label -> index to label },
                selected = selectedIndex,
                onSelected = onSelectedIndexChange,
                modifier = modifier.fillMaxWidth(),
                enabled = enabled,
            )
        }

        UiMode.Fluent -> FluentContent {
            FluentSegmentedControl(modifier = modifier.fillMaxWidth().selectableGroup()) {
                labels.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    val position = when {
                        labels.size == 1 -> FluentSegmentedItemPosition.Center
                        index == 0 -> FluentSegmentedItemPosition.Start
                        index == labels.lastIndex -> FluentSegmentedItemPosition.End
                        else -> FluentSegmentedItemPosition.Center
                    }
                    FluentSegmentedButton(
                        checked = selected,
                        onCheckedChanged = {
                            if (!selected) onSelectedIndexChange(index)
                        },
                        enabled = enabled,
                        position = position,
                        modifier = Modifier
                            .weight(1f)
                            .semantics {
                                role = Role.RadioButton
                                this.selected = selected
                            },
                        text = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        }

        UiMode.Material -> {
            val haptic = LocalHapticFeedback.current
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            ) {
                labels.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    ToggleButton(
                        checked = selected,
                        onCheckedChange = {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                onSelectedIndexChange(index)
                            }
                        },
                        enabled = enabled,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = ToggleButtonDefaults.MinHeight)
                            .semantics { role = Role.RadioButton },
                        colors = ToggleButtonDefaults.colors(
                            checkedContainerColor = MaterialTheme.colorScheme.primary,
                            checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        shapes = when {
                            labels.size == 1 -> ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.MinHeight)
                            index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            index == labels.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                    ) {
                        Text(text = label, maxLines = 1)
                    }
                }
            }
        }

        UiMode.Miuix -> Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            labels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Button(
                    onClick = {
                        if (!selected) onSelectedIndexChange(index)
                    },
                    enabled = enabled,
                    modifier = Modifier
                        .weight(1f)
                        .semantics {
                            role = Role.RadioButton
                            this.selected = selected
                        },
                    // Equal-width choices have less room than standalone MIUIX buttons.
                    // Preserve vertical padding, but leave space for the complete label.
                    insideMargin = PaddingValues(horizontal = 4.dp, vertical = 13.dp),
                    colors = if (selected) {
                        ButtonDefaults.buttonColorsPrimary()
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                ) {
                    MiuixText(
                        text = label,
                        modifier = Modifier.fillMaxWidth(),
                        style = MiuixTheme.textStyles.button,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Native layout options for a single-choice group. */
enum class AdaptiveSingleChoicePresentation { Buttons, Tabs }

/**
 * Uses native tabs on Material and enabled MIUIX. Unsupported modes and disabled MIUIX
 * use the standard single-choice buttons.
 */
@Composable
fun AdaptiveSingleChoiceButtonGroup(
    labels: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    presentation: AdaptiveSingleChoicePresentation,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (labels.isEmpty()) return
    if (presentation == AdaptiveSingleChoicePresentation.Tabs) {
        when (LocalUiMode.current) {
            UiMode.Material -> {
                MaterialHorizontalSingleChoiceTabs(labels, selectedIndex, onSelectedIndexChange, modifier, enabled)
                return
            }

            UiMode.Miuix -> if (enabled) {
                MiuixHorizontalSingleChoiceTabs(labels, selectedIndex, onSelectedIndexChange, modifier)
                return
            }

            else -> Unit
        }
    }
    AdaptiveSingleChoiceButtonGroup(labels, selectedIndex, onSelectedIndexChange, modifier, enabled)
}

/** A grouped preference with inline choices. Selection and callbacks are owned by the caller. */
@Composable
fun NativeSettingsChoiceGroup(
    headline: String,
    summary: String? = null,
    labels: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    choicePadding: PaddingValues = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
) {
    NativeSettingsGroup(modifier = modifier) {
        NativeSettingsItem(
            headline = headline,
            supportingContent = summary?.let { value -> { Text(value) } },
            leadingContent = leadingContent,
            enabled = enabled,
        )
        AdaptiveSingleChoiceButtonGroup(
            labels = labels,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = onSelectedIndexChange,
            modifier = Modifier.padding(choicePadding),
            enabled = enabled,
        )
    }
}
