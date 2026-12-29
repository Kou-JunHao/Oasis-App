/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */

@file:Suppress("ktlint:standard:function-naming")

package io.github.xiaotong6666.uihelper.glasmio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTextStyle
import io.github.neoruaa.glasmio.core.IosTextVariant
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.core.LocalGlassDimensions
import io.github.neoruaa.glasmio.core.systemGray5
import io.github.neoruaa.glasmio.glass.GlassSurface
import io.github.neoruaa.glasmio.glass.NavigationGlassMaterial
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceEntry
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow

private fun collapsedEnter(): EnterTransition = expandVertically(tween(280, delayMillis = 90), expandFrom = Alignment.Top) +
    fadeIn(tween(150, delayMillis = 90))

private fun collapsedExit(): ExitTransition = shrinkVertically(tween(280), shrinkTowards = Alignment.Top) + fadeOut(tween(150))

/** Share the same expansion state as the header to coordinate overview and detail motion. */
@Composable
fun GlasmioExpandableCardBody(
    transition: Transition<Boolean>,
    collapsedContent: @Composable ColumnScope.() -> Unit,
    overviewContent: @Composable ColumnScope.() -> Unit,
    detailContent: @Composable ColumnScope.() -> Unit,
    footerContent: @Composable ColumnScope.() -> Unit,
) {
    transition.AnimatedVisibility(
        visible = { !it },
        enter = collapsedEnter(),
        exit = collapsedExit(),
    ) {
        Column(Modifier.fillMaxWidth(), content = collapsedContent)
    }
    transition.AnimatedVisibility(
        visible = { it },
        enter = expandVertically(tween(280), expandFrom = Alignment.Top) +
            fadeIn(tween(160, delayMillis = 120)),
        exit = shrinkVertically(tween(280), shrinkTowards = Alignment.Top) + fadeOut(tween(120)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = overviewContent,
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                content = detailContent,
            )
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), content = footerContent)
        }
    }
}

/** A content row inside a card, with the same insets and type as the native grouped list. */
@Composable
fun GlasmioCardRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showDisclosure: Boolean = false,
    onClick: (() -> Unit)? = null,
    showTopSeparator: Boolean = false,
    eyebrow: String? = null,
    subtitleMaxLines: Int = 2,
    subtitleVisible: Boolean = true,
    expansionTransition: Transition<Boolean>? = null,
) {
    GlasmioContent {
        if (expansionTransition != null) {
            val stacked = LocalDensity.current.fontScale >= 1.5f
            // Put the animated subtitle inside the title slot. PreferenceEntry uses a
            // 52.dp minimum (not a fixed height) when its description/content slots are null.
            GlasmioPreferenceEntry(
                modifier = modifier,
                title = {
                    Column {
                        Text(title, style = IosTypography.headline, color = LocalGlassColors.current.content)
                        subtitle?.let { label ->
                            expansionTransition.AnimatedVisibility(
                                visible = { !it },
                                enter = collapsedEnter(),
                                exit = collapsedExit(),
                            ) {
                                Text(
                                    label,
                                    style = IosTypography.subheadline,
                                    color = LocalGlassColors.current.secondaryContent,
                                    maxLines = if (stacked) Int.MAX_VALUE else subtitleMaxLines,
                                    overflow = if (stacked) TextOverflow.Clip else TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (stacked && trailing != null) {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.End,
                            ) { trailing() }
                        }
                    }
                },
                icon = leading,
                trailingContent = if (stacked) null else trailing,
                onClick = onClick,
                showTopSeparator = showTopSeparator,
            )
        } else if (eyebrow != null) {
            val stacked = LocalDensity.current.fontScale >= 1.5f
            val accessory: @Composable () -> Unit = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    trailing?.invoke()
                    if (showDisclosure) {
                        SfIcon(
                            "chevron.forward",
                            null,
                            size = 18.dp,
                            tint = LocalGlassColors.current.tertiaryContent,
                            mirrored = true,
                        )
                    }
                }
            }
            GlasmioPreferenceEntry(
                modifier = modifier,
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(eyebrow, style = IosTypography.footnote, color = LocalGlassColors.current.secondaryContent)
                        Text(title, style = IosTypography.headline, color = LocalGlassColors.current.content)
                        subtitle?.let {
                            Text(it, style = IosTypography.subheadline, color = LocalGlassColors.current.secondaryContent)
                        }
                    }
                },
                icon = leading,
                content = if (stacked) accessory else null,
                trailingContent = if (!stacked && (trailing != null || showDisclosure)) accessory else null,
                onClick = onClick,
                showTopSeparator = showTopSeparator,
            )
        } else {
            GlasmioListRow(
                titleContent = {
                    Text(title, style = IosTypography.body, color = LocalGlassColors.current.content)
                },
                modifier = modifier,
                subtitleContent = subtitle?.let {
                    @Composable {
                        // Preserve the standard list-row subtitle slot for non-expandable callers.
                        val label: @Composable () -> Unit = {
                            Text(
                                it,
                                style = IosTypography.subheadline,
                                color = LocalGlassColors.current.secondaryContent,
                                maxLines = subtitleMaxLines,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        AnimatedVisibility(
                            visible = subtitleVisible,
                            enter = collapsedEnter(),
                            exit = collapsedExit(),
                        ) { label() }
                    }
                },
                leading = leading,
                trailing = trailing,
                showDisclosure = showDisclosure,
                onClick = onClick,
                showTopSeparator = showTopSeparator,
            )
        }
    }
}

/** Native grouped list for a small set of related rows. */
@Composable
fun GlasmioContentGroup(content: @Composable ColumnScope.() -> Unit) {
    GlasmioContent { GlasmioGroupedList(content = content) }
}

/** One featured surface over the surrounding page backdrop; ordinary list cards remain opaque. */
@Composable
fun GlasmioFeatureSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlasmioContent {
        GlassSurface(
            modifier = modifier,
            material = NavigationGlassMaterial.RegularLarge,
            onClick = onClick,
        ) {
            Column(Modifier.fillMaxWidth(), content = content)
        }
    }
}

/** Compact nested content, distinct from the outer regular-radius card. */
@Composable
fun GlasmioInsetSurface(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    color: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlasmioContent {
        val shape = ContinuousRoundedRectangle(LocalGlassDimensions.current.compactCornerRadius)
        Column(
            modifier = modifier.clip(shape).background(if (color == Color.Unspecified) LocalGlassColors.current.systemGray5 else color)
                .padding(contentPadding),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

/** Native text roles. Let the platform break mixed-script prose at natural word boundaries. */
@Composable
fun GlasmioContentText(
    text: String,
    role: IosTextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    GlasmioContent {
        val colors = LocalGlassColors.current
        val style = GlasmioTheme.textStyles[role, IosTextVariant.Regular]
        Text(
            text = text,
            modifier = modifier,
            style = style,
            color = if (color != Color.Unspecified) {
                color
            } else {
                when (role) {
                    IosTextStyle.Caption1, IosTextStyle.Caption2, IosTextStyle.Footnote, IosTextStyle.Subheadline -> colors.secondaryContent
                    else -> colors.content
                }
            },
            maxLines = maxLines,
            overflow = overflow,
        )
    }
}
