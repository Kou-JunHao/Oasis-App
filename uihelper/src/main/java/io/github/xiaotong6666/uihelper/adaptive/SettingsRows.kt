/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.surface.CardColor
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceEntry
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceGroupTitle
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioPopUpButton
import io.github.neoruaa.glasmio.ui.GlasmioSwitch
import io.github.xiaotong6666.uihelper.fluent.FluentCardLayer
import io.github.xiaotong6666.uihelper.fluent.FluentContent
import io.github.xiaotong6666.uihelper.fluent.FluentPopupMenu
import io.github.xiaotong6666.uihelper.fluent.FluentRadioSelectionDialog
import io.github.xiaotong6666.uihelper.glasmio.GlasmioAdaptiveIcon
import io.github.xiaotong6666.uihelper.glasmio.GlasmioContent
import io.github.xiaotong6666.uihelper.miuix.primitive.SettingsDropdownItemMiuix
import io.github.xiaotong6666.uihelper.miuix.primitive.SettingsNavigationItemMiuix
import io.github.xiaotong6666.uihelper.miuix.primitive.SettingsToggleItemMiuix
import io.github.xiaotong6666.uihelper.mode.LocalGlasmioConfig
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import io.github.xiaotong6666.uihelper.popup.OffsetAnchoredPopupMenu
import io.github.xiaotong6666.uihelper.popup.PopupMenuAlignment
import io.github.xiaotong6666.uihelper.popup.PopupMenuGroup
import io.github.xiaotong6666.uihelper.popup.PopupMenuItem
import io.github.xiaotong6666.uihelper.popup.trackPopupMenuPressPosition
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import io.github.composefluent.component.DropDownButton as FluentDropDownButton
import io.github.composefluent.component.Switcher as FluentSwitcher
import io.github.composefluent.icons.Icons as FluentIcons
import io.github.composefluent.icons.regular.ChevronRight as FluentChevronRight
import io.github.composefluent.surface.Card as FluentCard
import io.github.composefluent.surface.CardDefaults as FluentCardDefaults
import top.yukonga.miuix.kmp.basic.Text as MiuixText

/** Keep text readable on narrow windows with large system fonts; controls move below the prose. */
@Composable
private fun stackGlasmioSettingAccessory(): Boolean {
    val scale = LocalDensity.current.fontScale
    return scale >= 1.8f || (scale >= 1.5f && LocalConfiguration.current.screenWidthDp <= 400)
}

private val NativeSettingsMiuixItemInset = 16.dp
private val NativeSettingsMiuixItemPadding =
    PaddingValues(horizontal = NativeSettingsMiuixItemInset, vertical = 14.dp)
private val NativeSettingsMaterialItemPadding =
    PaddingValues(start = 24.dp, top = 16.dp, end = 16.dp, bottom = 16.dp)

/**
 * Settings section with a native MIUIX title and an M3E compact section title.
 */
@Composable
fun NativeSettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    materialBadgeColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    materialBadgeContentColor: Color = MaterialTheme.colorScheme.onSurface,
    materialBadgeTextStyle: TextStyle = MaterialTheme.typography.labelSmall,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(adaptiveValue(material = 10.dp, miuix = 2.dp, glasmio = 0.dp)),
    ) {
        when (LocalUiMode.current) {
            UiMode.Miuix -> Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.padding(bottom = 4.dp)) { SmallTitle(title) }
                badge?.let {
                    MiuixText(
                        text = it,
                        modifier = Modifier
                            .background(MiuixTheme.colorScheme.surfaceContainer, RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 1.dp),
                        style = MiuixTheme.textStyles.footnote1.copy(fontFeatureSettings = "tnum"),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }

            UiMode.Glasmio -> GlasmioContent {
                GlasmioPreferenceGroupTitle(listOfNotNull(title, badge).joinToString("  "), Modifier.semantics { heading() })
            }

            UiMode.Fluent -> FluentContent {
                val colors = FluentTheme.colors
                Row(
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.semantics { heading() },
                        style = FluentTheme.typography.bodyStrong,
                        color = colors.text.text.primary,
                    )
                    badge?.let {
                        Text(
                            text = it,
                            modifier = Modifier
                                .background(colors.subtleFill.secondary, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                            style = FluentTheme.typography.caption.copy(fontFeatureSettings = "tnum"),
                            color = colors.text.text.secondary,
                        )
                    }
                }
            }

            UiMode.Material -> Row(
                modifier = Modifier.padding(start = 24.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                androidx.compose.material3.Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                badge?.let {
                    androidx.compose.material3.Text(
                        text = it,
                        modifier = Modifier
                            .background(materialBadgeColor, RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 1.dp),
                        style = materialBadgeTextStyle.copy(fontFeatureSettings = "tnum"),
                        color = materialBadgeContentColor,
                    )
                }
            }
        }
        content()
    }
}

/**
 * One logical settings block. MIUIX groups rows in one native Card; Material keeps segmented rows
 * separate so expressive state shapes remain intact.
 */
@Composable
fun NativeSettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> Card(
            modifier = modifier.fillMaxWidth(),
            insideMargin = PaddingValues(0.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }

        UiMode.Glasmio -> GlasmioContent {
            GlasmioGroupedList(modifier = modifier, content = content)
        }

        UiMode.Fluent -> FluentContent {
            Column(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
        }

        UiMode.Material -> Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            content = content,
        )
    }
}

@Composable
fun NativeSettingsItemShapes(index: Int = 0, count: Int = 1): ListItemShapes {
    val position = LocalNativeSettingsGroupPosition.current
    val actualIndex = position?.index ?: index
    val actualCount = position?.count ?: count
    val shapes = MaterialTheme.shapes
    return remember(actualIndex, actualCount, shapes) {
        val outer = shapes.large.topStart
        fun shape(inner: CornerSize) = nativeSettingsSegmentShape(actualIndex, actualCount, inner, outer)
        ListItemShapes(
            shape = shape(shapes.extraSmall.topStart),
            selectedShape = shape(shapes.large.topStart),
            pressedShape = shape(shapes.large.topStart),
            focusedShape = shape(shapes.large.topStart),
            hoveredShape = shape(shapes.medium.topStart),
            draggedShape = shape(shapes.large.topStart),
        )
    }
}

fun nativeSettingsSegmentShape(
    index: Int,
    count: Int,
    inner: CornerSize,
    outer: CornerSize,
): CornerBasedShape {
    val top = if (index == 0) outer else inner
    val bottom = if (index == count - 1) outer else inner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
}

@Composable
fun NativeSettingsItemColors(
    containerColor: Color = MaterialTheme.colorScheme.surfaceBright,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    supportingColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
): ListItemColors = ListItemDefaults.segmentedColors(
    containerColor = containerColor,
    contentColor = contentColor,
    leadingContentColor = contentColor,
    trailingContentColor = supportingColor,
    supportingContentColor = supportingColor,
    disabledContainerColor = containerColor,
    disabledContentColor = contentColor,
    disabledLeadingContentColor = contentColor,
    disabledTrailingContentColor = supportingColor,
    disabledSupportingContentColor = supportingColor,
)

/**
 * Slot-based row for app-specific settings that are richer than the high-level Settings*Item
 * helpers. Callers own the semantic content; uihelper owns the native widget family.
 */
@Composable
fun NativeSettingsItem(
    headline: String,
    modifier: Modifier = Modifier,
    materialShapes: ListItemShapes? = null,
    index: Int = 0,
    count: Int = 1,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    materialColors: ListItemColors = NativeSettingsItemColors(),
    leadingContent: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> BasicComponent(
            modifier = modifier,
            startAction = leadingContent,
            endActions = trailingContent?.let { trailing -> { trailing() } },
            onClick = onClick,
            enabled = enabled,
            insideMargin = NativeSettingsMiuixItemPadding,
        ) {
            MiuixText(
                text = headline,
                style = MiuixTheme.textStyles.headline1,
                color = MiuixTheme.colorScheme.onSurface,
            )
            CompositionLocalProvider(
                LocalTextStyle provides MiuixTheme.textStyles.body2,
                LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary,
            ) {
                supportingContent?.invoke()
            }
        }

        UiMode.Glasmio -> GlasmioContent {
            val colors = LocalGlassColors.current
            GlasmioPreferenceEntry(
                title = { Text(headline, style = IosTypography.body, color = colors.content) },
                modifier = modifier,
                onClick = onClick,
                isEnabled = enabled,
                icon = leadingContent?.let { leading -> { GlasmioSettingsIconSlot { leading() } } },
                content = supportingContent?.let { supporting ->
                    @Composable {
                        CompositionLocalProvider(
                            LocalTextStyle provides IosTypography.subheadline,
                            LocalContentColor provides colors.secondaryContent,
                            content = supporting,
                        )
                    }
                },
                trailingContent = trailingContent ?: onClick?.let { { GlasmioSettingsAccessory("chevron.forward") } },
                showTopSeparator = (LocalNativeSettingsGroupPosition.current?.index ?: index) > 0,
            )
        }

        UiMode.Fluent -> FluentContent {
            val colors = FluentTheme.colors
            val rowContent: @Composable () -> Unit = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 66.dp)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    leadingContent?.invoke()
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = headline,
                            style = FluentTheme.typography.body,
                            color = colors.text.text.primary,
                        )
                        supportingContent?.let { supporting ->
                            CompositionLocalProvider(
                                LocalTextStyle provides FluentTheme.typography.caption,
                                LocalContentColor provides colors.text.text.secondary,
                                content = supporting,
                            )
                        }
                    }
                    trailingContent?.invoke()
                }
            }
            val cardFill = MaterialTheme.colorScheme.surfaceContainer
            val cardStroke = MaterialTheme.colorScheme.outline
            val cardText = colors.text.text.primary
            if (onClick == null) {
                FluentCardLayer(
                    modifier = modifier.fillMaxWidth(),
                    color = cardFill,
                    content = rowContent,
                )
            } else {
                val cardScheme = FluentCardDefaults.cardColors(
                    default = CardColor(
                        fillColor = cardFill,
                        contentColor = cardText,
                        borderBrush = SolidColor(cardStroke),
                    ),
                    hovered = CardColor(
                        fillColor = colors.background.card.secondary,
                        contentColor = cardText,
                        borderBrush = SolidColor(cardStroke),
                    ),
                    pressed = CardColor(
                        fillColor = colors.background.card.tertiary,
                        contentColor = cardText,
                        borderBrush = SolidColor(cardStroke),
                    ),
                    disabled = CardColor(
                        fillColor = colors.control.disabled,
                        contentColor = colors.text.text.disabled,
                        borderBrush = SolidColor(cardStroke),
                    ),
                )
                FluentCard(
                    onClick = onClick,
                    modifier = modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    disabled = !enabled,
                    cardColors = cardScheme,
                    content = rowContent,
                )
            }
        }

        UiMode.Material -> {
            val materialSupporting: (@Composable () -> Unit)? = if (supportingContent == null) {
                null
            } else {
                {
                    CompositionLocalProvider(
                        LocalTextStyle provides MaterialTheme.typography.bodyMedium,
                        LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        supportingContent()
                    }
                }
            }
            val shapes = materialShapes ?: NativeSettingsItemShapes(index = index, count = count)
            val headlineContent: @Composable () -> Unit = {
                androidx.compose.material3.Text(
                    text = headline,
                    style = MaterialTheme.typography.bodyLargeEmphasized,
                )
            }
            if (onClick == null) {
                SegmentedListItem(
                    shapes = shapes,
                    modifier = modifier,
                    enabled = enabled,
                    leadingContent = leadingContent,
                    trailingContent = trailingContent,
                    verticalAlignment = Alignment.CenterVertically,
                    supportingContent = materialSupporting,
                    colors = materialColors,
                    contentPadding = NativeSettingsMaterialItemPadding,
                    content = headlineContent,
                )
            } else {
                SegmentedListItem(
                    onClick = onClick,
                    shapes = shapes,
                    modifier = modifier,
                    enabled = enabled,
                    leadingContent = leadingContent,
                    trailingContent = trailingContent,
                    verticalAlignment = Alignment.CenterVertically,
                    supportingContent = materialSupporting,
                    colors = materialColors,
                    contentPadding = NativeSettingsMaterialItemPadding,
                    content = headlineContent,
                )
            }
        }
    }
}

/**
 * A navigation action occupying a full row in the same settings group as switches.
 * MIUIX uses a native ArrowPreference; Material keeps the group's segmented geometry
 * and a real clickable ListItem (never a separate floating button).
 */
@Composable
fun NativeSettingsNavigationItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    materialColors: ListItemColors = NativeSettingsItemColors(),
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> SettingsNavigationItemMiuix(
            title = title,
            description = description,
            icon = icon,
            onClick = onClick,
        )

        UiMode.Glasmio -> GlasmioContent {
            GlasmioPreferenceEntry(
                title = { Text(title, style = IosTypography.body, color = LocalGlassColors.current.content) },
                modifier = modifier,
                description = description?.takeIf { it.isNotBlank() },
                icon = icon?.let { { GlasmioSettingsIcon(it) } },
                onClick = onClick,
                trailingContent = { GlasmioSettingsAccessory("chevron.forward") },
                showTopSeparator = (LocalNativeSettingsGroupPosition.current?.index ?: 0) > 0,
            )
        }

        UiMode.Fluent -> FluentContent {
            NativeSettingsItem(
                headline = title,
                modifier = modifier,
                onClick = onClick,
                leadingContent = icon?.let {
                    {
                        AdaptiveIcon(
                            imageVector = it,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = FluentTheme.colors.text.text.primary,
                        )
                    }
                },
                supportingContent = description?.takeIf { it.isNotBlank() }?.let { { Text(it) } },
                trailingContent = {
                    Icon(
                        imageVector = FluentIcons.Regular.FluentChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = FluentTheme.colors.text.text.secondary,
                    )
                },
            )
        }

        UiMode.Material -> NativeSettingsItem(
            headline = title,
            modifier = modifier,
            materialShapes = NativeSettingsItemShapes(index = 0, count = 1),
            materialColors = materialColors,
            onClick = onClick,
            leadingContent = icon?.let {
                { NativeSettingsIconTile(icon = it) }
            },
            supportingContent = description?.takeIf { it.isNotBlank() }?.let { text ->
                { Text(text) }
            },
            trailingContent = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )
    }
}

/**
 * Page-level switch treatment matching Android Settings: a prominent tonal container instead of
 * a normal segmented preference row. Use this for the primary switch of a page, not ordinary
 * settings toggles.
 */
@Composable
fun NativeSettingsMainSwitchItem(
    checked: Boolean,
    title: String,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    glasmioOnTintColor: Color = LocalGlasmioConfig.current.switchOnTintColor,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> SettingsToggleItemMiuix(
            checked = checked,
            title = title,
            description = description.orEmpty(),
            icon = null,
            onToggle = { onCheckedChange(!checked) },
        )

        UiMode.Glasmio -> GlasmioContent {
            GlasmioGroupedList(modifier = modifier) {
                GlasmioListRow(
                    title = title,
                    subtitle = description,
                    trailing = {
                        GlasmioSwitch(checked, onCheckedChange, onTintColor = glasmioOnTintColor)
                    },
                    showTopSeparator = false,
                )
            }
        }

        UiMode.Fluent -> FluentContent {
            NativeSettingsItem(
                headline = title,
                modifier = modifier,
                onClick = { onCheckedChange(!checked) },
                supportingContent = description?.let { { Text(it) } },
                trailingContent = {
                    FluentSwitcher(
                        checked = checked,
                        onCheckStateChange = onCheckedChange,
                    )
                },
            )
        }

        UiMode.Material -> Surface(
            modifier = modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .toggleable(
                    value = checked,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                ),
            shape = MaterialTheme.shapes.extraLarge,
            color = if (checked) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
            contentColor = if (checked) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (!description.isNullOrBlank()) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalContentColor.current.copy(alpha = 0.78f),
                        )
                    }
                }
                Switch(
                    checked = checked,
                    onCheckedChange = null,
                    thumbContent = if (checked) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

/**
 * AOSP-style list preference: Material opens a radio dialog from the whole row while MIUIX keeps
 * its native overlay dropdown treatment.
 */
@Composable
fun NativeSettingsListPreference(
    title: String,
    description: String,
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    materialShapes: ListItemShapes? = null,
    materialColors: ListItemColors = NativeSettingsItemColors(),
    materialIconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    if (items.isEmpty()) return
    when (LocalUiMode.current) {
        UiMode.Miuix -> SettingsDropdownItemMiuix(
            title = title,
            description = description,
            items = items,
            selectedIndex = selectedIndex,
            icon = icon,
            onItemSelected = onItemSelected,
        )

        UiMode.Fluent -> FluentContent {
            var dialogVisible by remember { mutableStateOf(false) }
            val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
            NativeSettingsItem(
                headline = title,
                modifier = modifier,
                onClick = { dialogVisible = true },
                leadingContent = icon?.let {
                    {
                        AdaptiveIcon(
                            imageVector = it,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = FluentTheme.colors.text.text.primary,
                        )
                    }
                },
                supportingContent = description.takeIf { it.isNotBlank() }?.let { text ->
                    { Text(text) }
                },
                trailingContent = {
                    Text(
                        text = items[safeIndex],
                        style = FluentTheme.typography.body,
                        color = FluentTheme.colors.text.text.secondary,
                    )
                },
            )
            if (dialogVisible) {
                FluentRadioSelectionDialog(
                    title = title,
                    items = items,
                    selectedIndex = safeIndex,
                    onItemSelected = { index ->
                        dialogVisible = false
                        onItemSelected(index)
                    },
                    onDismiss = { dialogVisible = false },
                )
            }
        }

        UiMode.Material, UiMode.Glasmio -> {
            var dialogVisible by remember { mutableStateOf(false) }
            val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
            val haptics = LocalHapticFeedback.current

            NativeSettingsItem(
                headline = title,
                modifier = modifier,
                materialShapes = materialShapes ?: NativeSettingsItemShapes(index = 0, count = 1),
                materialColors = materialColors,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    dialogVisible = true
                },
                leadingContent = icon?.let {
                    { NativeSettingsIconTile(icon = it, materialTint = materialIconTint) }
                },
                supportingContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = items[safeIndex],
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )

            if (dialogVisible) {
                AlertDialog(
                    onDismissRequest = { dialogVisible = false },
                    title = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    },
                    text = {
                        Column {
                            items.forEachIndexed { index, label ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .selectable(
                                            selected = index == safeIndex,
                                            role = Role.RadioButton,
                                            onClick = {
                                                dialogVisible = false
                                                onItemSelected(index)
                                            },
                                        )
                                        .padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(
                                        selected = index == safeIndex,
                                        onClick = null,
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { dialogVisible = false }) {
                            Text(text = androidx.compose.ui.res.stringResource(android.R.string.cancel))
                        }
                    },
                )
            }
        }
    }
}

/** Native switch-preference semantics while callers retain their Material token choices. */
@Composable
fun NativeSettingsToggleItem(
    checked: Boolean,
    title: String,
    description: String,
    icon: ImageVector? = null,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    materialShapes: ListItemShapes? = null,
    materialColors: ListItemColors = NativeSettingsItemColors(),
    materialIconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    glasmioOnTintColor: Color = LocalGlasmioConfig.current.switchOnTintColor,
) {
    NativeSettingsToggleItem(
        checked = checked,
        title = title,
        description = description,
        icon = icon,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        materialShapes = materialShapes,
        materialColors = materialColors,
        materialIconTint = materialIconTint,
        glasmioOnTintColor = glasmioOnTintColor,
        materialUseNativePressShape = false,
    )
}

/**
 * With [materialUseNativePressShape], Material uses the native interactive segmented row to morph
 * its shape on press. The row still has switch semantics and the trailing switch is passive.
 * Other skins are unaffected.
 */
@Composable
fun NativeSettingsToggleItem(
    checked: Boolean,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onCheckedChange: (Boolean) -> Unit,
    materialShapes: ListItemShapes? = null,
    materialColors: ListItemColors = NativeSettingsItemColors(),
    materialIconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    glasmioOnTintColor: Color = LocalGlasmioConfig.current.switchOnTintColor,
    materialUseNativePressShape: Boolean,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> SettingsToggleItemMiuix(
            checked = checked,
            title = title,
            description = description.takeIf { it.isNotBlank() }.orEmpty(),
            icon = icon,
            onToggle = { onCheckedChange(!checked) },
        )

        UiMode.Glasmio -> GlasmioContent {
            val stacked = stackGlasmioSettingAccessory()
            val switch: @Composable () -> Unit = {
                GlasmioSwitch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    onTintColor = glasmioOnTintColor,
                )
            }
            GlasmioPreferenceEntry(
                title = { Text(title, style = IosTypography.body, color = LocalGlassColors.current.content) },
                modifier = modifier,
                description = description.takeIf { it.isNotBlank() },
                icon = icon?.let { { GlasmioSettingsIcon(it) } },
                content = if (stacked) {
                    { Box(Modifier.padding(top = 8.dp)) { switch() } }
                } else {
                    null
                },
                trailingContent = if (stacked) null else switch,
                onClick = { onCheckedChange(!checked) },
                showTopSeparator = (LocalNativeSettingsGroupPosition.current?.index ?: 0) > 0,
            )
        }

        UiMode.Fluent -> FluentContent {
            NativeSettingsItem(
                headline = title,
                modifier = modifier.semantics {
                    role = Role.Switch
                    toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                },
                onClick = { onCheckedChange(!checked) },
                leadingContent = icon?.let {
                    { NativeSettingsIconTile(icon = it, materialTint = FluentTheme.colors.text.text.secondary) }
                },
                supportingContent = description.takeIf { it.isNotBlank() }?.let { text ->
                    { WrapSafeText(text = text) }
                },
                trailingContent = {
                    Box(Modifier.clearAndSetSemantics {}) {
                        FluentSwitcher(
                            checked = checked,
                            onCheckStateChange = onCheckedChange,
                        )
                    }
                },
            )
        }

        UiMode.Material -> {
            val shapes = materialShapes ?: NativeSettingsItemShapes(index = 0, count = 1)
            val rowModifier = if (materialUseNativePressShape) {
                modifier.semantics {
                    role = Role.Switch
                    toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                }
            } else {
                modifier.clip(shapes.shape).toggleable(
                    value = checked,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                )
            }
            NativeSettingsItem(
                headline = title,
                materialShapes = shapes,
                modifier = rowModifier,
                onClick = if (materialUseNativePressShape) {
                    { onCheckedChange(!checked) }
                } else {
                    null
                },
                materialColors = materialColors,
                leadingContent = icon?.let {
                    { NativeSettingsIconTile(icon = it, materialTint = materialIconTint) }
                },
                supportingContent = description.takeIf { it.isNotBlank() }?.let { text ->
                    { WrapSafeText(text = text) }
                },
                trailingContent = {
                    Switch(
                        checked = checked,
                        onCheckedChange = null,
                        thumbContent = {
                            Icon(
                                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedIconColor = MaterialTheme.colorScheme.primary,
                            uncheckedIconColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                    )
                },
            )
        }
    }
}

/** Native dropdown preference with MIUIX overlay selection and an M3E segmented trailing pill. */
@Composable
fun NativeSettingsDropdownItem(
    title: String,
    description: String,
    items: List<String>,
    selectedIndex: Int,
    icon: ImageVector? = null,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    materialShapes: ListItemShapes? = null,
    materialColors: ListItemColors = NativeSettingsItemColors(),
    materialIconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    materialSelectionContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    materialSelectionContentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    if (items.isEmpty()) return
    when (LocalUiMode.current) {
        UiMode.Miuix -> SettingsDropdownItemMiuix(
            title = title,
            description = description.takeIf { it.isNotBlank() }.orEmpty(),
            items = items,
            selectedIndex = selectedIndex,
            icon = icon,
            onItemSelected = onItemSelected,
        )

        UiMode.Glasmio -> GlasmioContent {
            val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
            val stacked = stackGlasmioSettingAccessory()
            val picker: @Composable () -> Unit = {
                GlasmioPopUpButton(
                    selected = safeIndex,
                    items = items.indices.toList(),
                    onSelected = onItemSelected,
                    label = { items[it] },
                )
            }
            GlasmioPreferenceEntry(
                title = { Text(title, style = IosTypography.body, color = LocalGlassColors.current.content) },
                modifier = modifier,
                description = description.takeIf { it.isNotBlank() },
                icon = icon?.let { { GlasmioSettingsIcon(it) } },
                showTopSeparator = (LocalNativeSettingsGroupPosition.current?.index ?: 0) > 0,
                content = if (stacked) {
                    { Box(Modifier.padding(top = 8.dp)) { picker() } }
                } else {
                    null
                },
                trailingContent = if (stacked) null else picker,
            )
        }

        UiMode.Fluent -> FluentContent {
            var expanded by remember { mutableStateOf(false) }
            val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
            DisposableEffect(Unit) {
                onDispose { expanded = false }
            }
            NativeSettingsItem(
                headline = title,
                modifier = modifier,
                onClick = { expanded = true },
                leadingContent = icon?.let {
                    { NativeSettingsIconTile(icon = it, materialTint = FluentTheme.colors.text.text.secondary) }
                },
                supportingContent = description.takeIf { it.isNotBlank() }?.let { text ->
                    { Text(text) }
                },
                trailingContent = {
                    Box {
                        FluentDropDownButton(onClick = { expanded = true }) {
                            Text(
                                text = items[safeIndex],
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        FluentPopupMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            groups = listOf(
                                PopupMenuGroup(
                                    items = items.mapIndexed { index, label ->
                                        PopupMenuItem(
                                            label = label,
                                            selected = index == safeIndex,
                                            onClick = { onItemSelected(index) },
                                        )
                                    },
                                ),
                            ),
                        )
                    }
                },
            )
        }

        UiMode.Material -> {
            var expanded by remember { mutableStateOf(false) }
            var anchorOffset by remember { mutableStateOf(IntOffset.Zero) }
            val haptics = LocalHapticFeedback.current
            val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
            Box(
                modifier = modifier.trackPopupMenuPressPosition { position ->
                    anchorOffset = IntOffset(
                        x = position.x.roundToInt(),
                        y = position.y.roundToInt(),
                    )
                },
            ) {
                NativeSettingsItem(
                    headline = title,
                    materialShapes = materialShapes ?: NativeSettingsItemShapes(index = 0, count = 1),
                    materialColors = materialColors,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        expanded = true
                    },
                    leadingContent = icon?.let {
                        { NativeSettingsIconTile(icon = it, materialTint = materialIconTint) }
                    },
                    supportingContent = description.takeIf { it.isNotBlank() }?.let { text ->
                        { Text(text) }
                    },
                    trailingContent = {
                        Text(
                            text = items[safeIndex],
                            modifier = Modifier.widthIn(max = 168.dp),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
                OffsetAnchoredPopupMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    anchorOffset = anchorOffset,
                    alignment = PopupMenuAlignment.TopEnd,
                    groups = listOf(
                        PopupMenuGroup(
                            items = items.mapIndexed { index, label ->
                                PopupMenuItem(
                                    label = label,
                                    selected = index == safeIndex,
                                    onClick = {
                                        expanded = false
                                        onItemSelected(index)
                                    },
                                )
                            },
                        ),
                    ),
                )
            }
        }
    }
}

@Composable
private fun GlasmioSettingsIconSlot(content: @Composable () -> Unit) {
    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun GlasmioSettingsIcon(icon: ImageVector, tint: Color = glasmioSettingsAccentColor()) {
    GlasmioSettingsIconSlot {
        // Use native symbols where the library ships an equivalent; preserve custom vectors otherwise.
        GlasmioAdaptiveIcon(icon, null, modifier = Modifier.size(23.dp), tint = tint, size = 23.dp)
    }
}

@Composable
fun GlasmioSettingsAccessory(symbol: String, contentDescription: String? = null, accent: Boolean = false) {
    GlasmioContent {
        val colors = LocalGlassColors.current
        SfIcon(
            symbol,
            contentDescription,
            size = 18.dp,
            tint = if (accent) colors.accent else colors.tertiaryContent,
            mirrored = symbol == "chevron.forward",
        )
    }
}

@Composable
fun glasmioSettingsAccentColor(): Color {
    val config = LocalGlasmioConfig.current
    val colors = LocalGlassColors.current
    return config.settingsIconTint.takeIf { it != Color.Unspecified }
        ?: if (config.monochromeSettingsIcons) colors.content else colors.accent
}

@Composable
fun NativeSettingsIconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    materialTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    miuixTint: Color = MaterialTheme.colorScheme.primary,
    glasmioTint: Color? = null,
) {
    if (LocalUiMode.current == UiMode.Glasmio) {
        GlasmioContent { Box(modifier) { GlasmioSettingsIcon(icon, glasmioTint ?: glasmioSettingsAccentColor()) } }
        return
    }
    if (LocalUiMode.current == UiMode.Fluent) {
        FluentContent {
            AdaptiveIcon(
                imageVector = icon,
                contentDescription = null,
                modifier = modifier.size(20.dp),
                tint = FluentTheme.colors.text.text.primary,
            )
        }
        return
    }
    NativeSettingsIconTile(modifier = modifier) {
        AdaptiveIcon(
            imageVector = icon,
            contentDescription = null,
            tint = adaptiveValue(material = materialTint, miuix = miuixTint),
        )
    }
}

@Composable
fun NativeSettingsIconTile(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.size(adaptiveValue(material = 28.dp, miuix = 28.dp, glasmio = 24.dp)),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun adaptiveMonochromeIconColor(
    materialColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
): Color = when (LocalUiMode.current) {
    UiMode.Material -> materialColor
    UiMode.Fluent -> FluentTheme.colors.text.text.secondary
    UiMode.Glasmio -> LocalGlassColors.current.secondaryContent
    UiMode.Miuix -> MiuixTheme.colorScheme.onBackground
}

@Composable
fun NativeSettingsFootnote(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    materialTitleStyle: TextStyle = MaterialTheme.typography.labelMedium,
    materialBodyStyle: TextStyle = MaterialTheme.typography.bodySmall,
) {
    if (LocalUiMode.current == UiMode.Glasmio) {
        GlasmioContent {
            val colors = LocalGlassColors.current
            Row(
                modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                icon?.let { GlasmioAdaptiveIcon(it, null, Modifier.size(16.dp), tint = colors.secondaryContent, size = 16.dp) }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    title?.let { Text(it, style = IosTypography.footnote, color = colors.secondaryContent) }
                    Text(text, style = IosTypography.footnote, color = colors.secondaryContent)
                }
            }
        }
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = adaptiveValue(material = 24.dp, miuix = NativeSettingsMiuixItemInset),
                end = 16.dp,
            )
            .padding(top = adaptiveValue(material = 0.dp, miuix = 6.dp)),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (icon != null) {
            AdaptiveIcon(
                imageVector = icon,
                contentDescription = null,
                tint = adaptiveValue(
                    material = MaterialTheme.colorScheme.onSurfaceVariant,
                    miuix = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                ),
                modifier = Modifier.padding(top = 1.dp).size(18.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (title != null) {
                WrapSafeText(
                    text = title,
                    style = adaptiveValue(
                        material = materialTitleStyle,
                        miuix = MiuixTheme.textStyles.footnote1,
                    ),
                    color = adaptiveValue(
                        material = MaterialTheme.colorScheme.onSurfaceVariant,
                        miuix = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    ),
                )
            }
            WrapSafeText(
                text = text,
                style = adaptiveValue(
                    material = materialBodyStyle,
                    miuix = MiuixTheme.textStyles.footnote2,
                ),
                color = adaptiveValue(
                    material = MaterialTheme.colorScheme.onSurfaceVariant,
                    miuix = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                ),
            )
        }
    }
}
